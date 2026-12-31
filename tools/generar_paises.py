"""
Arma app/src/main/res/raw/paises.txt a partir de Natural Earth 1:50m (dominio publico):
https://github.com/nvkelso/natural-earth-vector  ->  geojson/ne_50m_admin_0_countries.geojson

Uso:  python3 tools/generar_paises.py ne_50m_admin_0_countries.geojson app/src/main/res/raw/paises.txt

Formato (texto, una linea por anillo):
  @CODIGO|SOBERANIA|Nombre en espanol
  x0,y0 dx dy dx dy ...     (enteros en centesimas de grado; el primer punto es absoluto, el resto son diferencias)
"""
import json, sys, math

TOL = 0.03          # tolerancia de simplificacion en grados (unos 3 km)
MIN_ANILLO = 0.08   # se descartan islitas menores que esto (salvo la mas grande de cada pais)

NOMBRES = {
    "US": "Estados Unidos", "GB": "Reino Unido", "TW": "Taiwán", "CD": "Rep. Dem. del Congo", "CG": "Rep. del Congo",
    "KR": "Corea del Sur", "KP": "Corea del Norte", "CZ": "Chequia", "MK": "Macedonia del Norte", "CI": "Costa de Marfil",
    "SZ": "Esuatini", "TL": "Timor Oriental", "CV": "Cabo Verde", "BA": "Bosnia y Herzegovina", "VA": "Vaticano",
    "RU": "Rusia", "IR": "Irán", "SY": "Siria", "LA": "Laos", "VN": "Vietnam", "BO": "Bolivia", "VE": "Venezuela",
    "TZ": "Tanzania", "MD": "Moldavia", "PS": "Palestina", "XK": "Kosovo", "AE": "Emiratos Árabes Unidos",
}

def rdp(pts, tol):
    if len(pts) < 3: return pts
    keep = [False] * len(pts); keep[0] = keep[-1] = True
    stack = [(0, len(pts) - 1)]
    while stack:
        a, b = stack.pop()
        ax, ay = pts[a]; bx, by = pts[b]
        dx, dy = bx - ax, by - ay
        L = math.hypot(dx, dy)
        mx, mi = -1, -1
        for i in range(a + 1, b):
            px, py = pts[i]
            d = abs(dy * (px - ax) - dx * (py - ay)) / L if L else math.hypot(px - ax, py - ay)
            if d > mx: mx, mi = d, i
        if mx > tol:
            keep[mi] = True
            stack += [(a, mi), (mi, b)]
    return [p for p, k in zip(pts, keep) if k]

def diag(r):
    xs = [p[0] for p in r]; ys = [p[1] for p in r]
    return math.hypot(max(xs) - min(xs), max(ys) - min(ys))

def main(entrada, salida):
    d = json.load(open(entrada, encoding="utf-8"))
    lineas = []; n = 0
    for f in d["features"]:
        p = f["properties"]
        if p["ADM0_A3"] == "ATA": continue
        cod = p["ISO_A2_EH"] if p["ISO_A2_EH"] != "-99" else p["ADM0_A3"]
        nombre = NOMBRES.get(cod) or p.get("NAME_ES") or p["NAME"]
        g = f["geometry"]
        polis = g["coordinates"] if g["type"] == "MultiPolygon" else [g["coordinates"]]
        anillos = [rdp([(x, y) for x, y in poli[0]], TOL) for poli in polis]   # solo el borde exterior
        mayor = max(anillos, key=diag)
        out = []
        for r in anillos:
            if r is not mayor and diag(r) < MIN_ANILLO: continue
            if len(r) < 4 and r is not mayor: continue
            q = [(round(x * 100), round(y * 100)) for x, y in r]
            q2 = [q[0]] + [c for i, c in enumerate(q[1:], 1) if c != q[i - 1]]
            if len(q2) < 3: continue
            partes = ["%d,%d" % q2[0]]
            for i in range(1, len(q2)):
                partes.append("%d %d" % (q2[i][0] - q2[i - 1][0], q2[i][1] - q2[i - 1][1]))
            out.append(" ".join(partes)); n += len(q2)
        if not out: continue
        lineas.append("@%s|%s|%s" % (cod, p["SOV_A3"], nombre)); lineas += out
    open(salida, "w", encoding="utf-8").write("\n".join(lineas) + "\n")
    print(len(lineas), "lineas,", n, "puntos")

main(sys.argv[1], sys.argv[2])
