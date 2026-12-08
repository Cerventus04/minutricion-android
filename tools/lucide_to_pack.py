"""Genera los iconos del pack food_line de la app a partir de iconos de trazo en caja de 24.

Fuentes (en tools/iconos_fuente/): Lucide (ISC), Tabler (MIT) y dibujos propios para lo que no
existe en ninguna librería (pavo, pasta, patata). Todas van por TRAZO, no por relleno — por eso no
se usa Phosphor, que dibuja con rellenos y no admite ni el grosor del pack ni el detalle dorado.

El pack usa una caja de 32x32, trazo #F2F0EC de 1.35 con puntas redondeadas y UN detalle en dorado
(#C9A227). Para cada icono:

  1. se escala para que su lado mayor mida TARGET (la mediana medida en el pack: ~19 de 32), a
     partir de su contorno REAL (getBBox medido en el navegador), no de la caja de 24, porque cada
     icono ocupa una parte distinta de su caja;
  2. se centra en (16, 16);
  3. se compensa el grosor dentro del grupo (1.35 / escala), para que tras escalar el trazo final
     sea exactamente 1.35 como el resto del pack;
  4. los elementos indicados se pintan en dorado.

Uso:  python lucide_to_pack.py <carpeta_salida>
      (para instalar: python lucide_to_pack.py ../app/src/main/assets/icons/food_line)
"""
import json
import os
import re
import sys

TARGET = 19.0
STROKE = 1.35
WHITE = "#F2F0EC"
GOLD = "#C9A227"
SOURCES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "iconos_fuente")

# Contornos reales de cada SVG fuente (x, y, ancho, alto), medidos con getBBox().
BBOX = {
    "lucide/bean": [1.995, 1.995, 20.005, 20.005], "lucide/beef": [2.002, 2.004, 18.995, 19.996],
    "lucide/croissant": [2.513, 2.513, 19.487, 19.487],
    "lucide/drumstick": [1.984, 1.998, 20.015, 19.975],
    "lucide/ham": [2.002, 1.737, 20.311, 20.261], "lucide/milk": [7, 2, 10, 20],
    "lucide/nut": [2, 2, 20, 20], "lucide/rabbit": [2, 2, 20, 19],
    "lucide/sandwich": [2, 4.001, 20, 15.999], "lucide/shrimp": [1.954, 2, 19.936, 20],
    "lucide/soup": [3, 3, 19, 18], "lucide/sprout": [4, 3, 16, 18], "lucide/vegan": [2, 2, 20, 20],
    "lucide/microwave": [2, 4, 20, 17], "lucide/broccoli": [2, 2, 20, 20],
    "lucide/can-soda": [5, 2, 14, 20],
    "tabler/cheese": [3, 4.008, 18, 16],
    "propios/pavo": [2.5, 2.5, 19, 19], "propios/pasta": [2, 3.895, 20, 16.605],
    "propios/patata": [5.9, 2.5, 12, 19],
    "propios/barrita": [3.086, 4.683, 17.827, 14.635], "propios/tortitas": [4, 5.2, 16, 12.8],
    "propios/proteina": [6, 3.5, 12, 17.5], "propios/infantil": [8, 4.001, 8, 16.999],
    # medidos con svgelements (contorno geométrico sin trazo, lo mismo que getBBox)
    "lucide/beer": [3, 2, 18, 20], "lucide/cookie": [2, 2, 20, 20], "lucide/pizza": [2, 2, 20.001, 20.001],
    "propios/zumo": [4.5, 3, 17.5, 19], "propios/te": [2, 2.5, 18, 19.5],
    "propios/aceitunas": [3, 2.4, 18.6, 18.6], "propios/embutido": [2.5, 4, 19, 18],
    "propios/postre": [3, 7, 18, 14],
    # tercera tanda (identidad por alimento), medidos con svgelements
    "lucide/banana": [2, 2, 20.001, 20], "lucide/citrus": [2.001, 2.009, 19.994, 19.99],
    "lucide/cherry": [2, 2, 20, 20], "lucide/grape": [2, 2, 20, 20],
    "lucide/carrot": [2.27, 2, 19.73, 19.7], "lucide/leafy-green": [1.999, 1.999, 20.002, 20.025],
    "lucide/donut": [1.966, 1.992, 20, 20], "lucide/cake-slice": [3, 3, 18, 18],
    "lucide/lollipop": [3, 3, 18, 18], "lucide/ice-cream-bowl": [4, 3, 16, 18],
    "lucide/martini-oliva": [5, 3, 14, 19],
    "tabler/melon-semillas": [3.016, 3.342, 16.984, 16.658], "tabler/avocado": [3, 3, 18, 18],
    "tabler/mushroom": [4, 3, 16, 18], "tabler/pepper": [3, 4, 17, 15],
    "tabler/bowl-chopsticks": [3, 2, 18, 19], "tabler/bread-semillas": [3, 4, 17.999, 16],
    "tabler/baguette": [3, 3, 18, 17.998], "tabler/ice-cream": [8, 3, 8, 18.5],
    "tabler/bottle": [7, 2, 10, 19], "tabler/glass-champagne": [8, 3, 8, 18],
    "tabler/milkshake": [6, 3, 12, 18], "tabler/salt": [5.861, 4, 12.278, 16],
    "propios/fresa": [4.5, 3, 15, 18.5], "propios/arroz": [3, 3, 19, 17.5], "propios/arandanos": [4, 2.5, 16, 19], "propios/pina": [7, 3.5, 10, 18],
    "propios/tomate": [4, 3, 16, 18], "propios/ajo": [5, 2, 14, 19.5], "propios/maiz": [5.3, 2.5, 13.4, 19],
    "propios/magdalena": [3.767, 3.949, 16.466, 17.051], "propios/tortitas_americanas": [2.5, 7, 19, 13.5],
    "propios/gominolas": [4.93, 2.7, 14.14, 19.2], "propios/miel": [4, 1, 17.6, 20],
    "propios/mantequilla": [2.5, 7.5, 19, 13.5], "propios/conserva": [3.5, 6.5, 17, 12],
    "propios/pulpo": [3, 3, 18, 18], "propios/mejillon": [4.88, 3.61, 15.38, 17.18],
    "propios/bacon": [3, 6.038, 18, 12.424], "propios/isotonica": [7, 2, 10, 20],
    "propios/omega": [3.921, 2.5, 16.279, 17.579], "propios/chips": [5, 3.5, 13.5, 17],
}

# archivo del pack -> (fuente, índices de los elementos que van en dorado)
MAP = {
    "res":           ("lucide/beef",      [2]),             # el hueso redondo del filete
    "pollo":         ("lucide/drumstick", [1]),             # el hueso del muslo
    "cerdo":         ("lucide/ham",       [2]),             # el hueso del jamón
    "caza":          ("lucide/rabbit",    [3]),             # la oreja
    "mariscos":      ("lucide/shrimp",    [4]),             # las patas
    "panaderia":     ("lucide/croissant", [2, 3]),          # las puntas
    "frutos_secos":  ("lucide/nut",       [0]),             # el tallo
    "legumbres":     ("lucide/bean",      [1]),             # el hilio de la alubia
    "semillas":      ("lucide/sprout",    [1]),             # la hoja
    "carne_vegetal": ("lucide/vegan",     [0]),             # la hoja
    "fiambres":      ("lucide/sandwich",  [3]),             # el relleno
    "instantanea":   ("lucide/soup",      [3, 4, 5]),       # el vapor
    "leche":         ("lucide/milk",      [2]),             # el nivel de la leche
    # un táper se leía como caja de cartón; el microondas dice "plato preparado" sin dudas
    "preparados":    ("lucide/microwave", [1]),             # la ventana
    "verduras":      ("lucide/broccoli",  [0, 2]),          # detalles de los ramilletes
    "bebidas_lata":  ("lucide/can-soda",  [3, 4]),          # las bandas de la lata
    "quesos":        ("tabler/cheese",    [2, 3, 4]),       # los agujeros (Lucide no tiene queso)
    # sin equivalente en ninguna librería: dibujados a mano en el mismo estilo
    "pavo":          ("propios/pavo",     [0, 1]),          # la cola en abanico
    "pasta":         ("propios/pasta",    [6, 7]),          # la albahaca
    "tuberculos":    ("propios/patata",   [1, 2, 3, 4, 5]), # los ojos de la patata
    # añadidos tras auditar ~10.000 productos reales: no había icono para ellos
    "barrita":       ("propios/barrita",  [3, 4, 5, 6]),    # trocitos de fruto seco/cereal
    "tortitas":      ("propios/tortitas", [3, 4, 5, 6]),    # granos inflados
    "proteina":      ("propios/proteina", [2, 3]),          # la etiqueta del bote
    "infantil":      ("propios/infantil", [3, 4]),          # las marcas de medida del biberón
    # segunda auditoría: tipos frecuentes que compartían un icono genérico o equivocado
    "galletas":      ("lucide/cookie",    [1, 2, 3, 4, 5]), # las pepitas (antes: el caramelo)
    "cerveza":       ("lucide/beer",      [3]),             # la espuma (antes: la copa de vino)
    "pizza":         ("lucide/pizza",     [0, 1, 3]),       # los ingredientes (antes: el microondas)
    "zumo":          ("propios/zumo",     [3, 4]),          # la rodaja de naranja
    "te":            ("propios/te",       [3]),             # la etiqueta de la bolsita
    "aceitunas":     ("propios/aceitunas", [1]),            # el relleno de pimiento
    "embutidos":     ("propios/embutido", [3, 4, 5]),       # la grasa de la rodaja
    "postres":       ("propios/postre",   [1]),             # el caramelo del flan
    # tercera tanda: iconos con identidad propia para lo que más se come y lo más repetido del catálogo
    "platano":       ("lucide/banana",          [0]),        # el rabo
    "citricos":      ("lucide/citrus",          [2, 3]),     # los gajos
    "cereza":        ("lucide/cherry",          [3]),        # la hoja
    "uvas":          ("lucide/grape",           [0]),        # el rabillo
    "fresa":         ("propios/fresa",          [2]),        # las hojas (rediseñada: la redonda no gustó)
    "arandanos":     ("propios/arandanos",      [4]),        # la hoja
    "pina":          ("propios/pina",           [2]),        # la corona
    "sandia":        ("tabler/melon-semillas",  [1]),        # las pepitas (añadidas a Tabler)
    "aguacate":      ("tabler/avocado",         [1]),        # el hueso
    "tomate":        ("propios/tomate",         [2]),        # el cáliz
    "zanahoria":     ("lucide/carrot",          [1, 2]),     # las hojas
    "lechuga":       ("lucide/leafy-green",     [1]),        # el nervio
    "setas":         ("tabler/mushroom",        [1]),        # el pie
    "pimiento":      ("tabler/pepper",          [1]),        # el rabo
    "ajo":           ("propios/ajo",            [2]),        # los dientes
    "maiz":          ("propios/maiz",           [2]),        # las hojas de la mazorca
    "arroz":         ("propios/arroz",          [3]),        # los palillos (cuenco con el arroz a la vista)
    "pan_molde":     ("tabler/bread-semillas",  [1]),        # la miga (añadida a Tabler)
    "baguette":      ("tabler/baguette",        [1, 2, 3]),  # los cortes
    "magdalena":     ("propios/magdalena",      [2]),        # el copete
    "donut":         ("lucide/donut",           [1]),        # el agujero
    "tarta":         ("lucide/cake-slice",      [0]),        # la guinda
    "tortitas_americanas": ("propios/tortitas_americanas", [3]),  # el sirope
    "gominolas":     ("propios/gominolas",      [1]),        # el brillo (osito de una sola silueta)
    "piruleta":      ("lucide/lollipop",        [2]),        # la espiral
    "helado_tarrina": ("lucide/ice-cream-bowl", [2]),        # la bola de arriba
    "polo":          ("tabler/ice-cream",       [2, 3]),     # las franjas
    "miel":          ("propios/miel",           [2, 4]),     # el chorreón y el cazo
    "mantequilla":   ("propios/mantequilla",    [2]),        # la cara de arriba
    "conserva":      ("propios/conserva",       [2]),        # la anilla de la lata
    "pulpo":         ("propios/pulpo",          [2]),        # los ojos
    "mejillon":      ("propios/mejillon",       [2]),        # la línea de la concha (dos mejillones cruzados)
    "bacon":         ("propios/bacon",          [2]),        # la grasa
    "agua":          ("tabler/bottle",          [2]),        # el nivel del agua
    "licores":       ("lucide/martini-oliva",   [3]),        # la aceituna (añadida a Lucide)
    "cava":          ("tabler/glass-champagne", [2]),        # la superficie
    "batido":        ("tabler/milkshake",       [0]),        # la nata
    "isotonica":     ("propios/isotonica",      [2]),        # el rayo
    "omega":         ("propios/omega",          [2]),        # la gota de aceite
    "chips":         ("propios/chips",          [1]),        # la patata frita
    "sal":           ("tabler/salt",            [0, 1, 2]),  # los agujeros
}

ELEMENT = re.compile(r"<(path|circle|rect|line|ellipse|polyline|polygon)\b([^>]*?)/?>")


def build_svg(raw, bbox, gold):
    """SVG de 24 (Lucide o Tabler, ambos por trazo) -> SVG del pack. `bbox` = contorno real."""
    raw = re.sub(r"<!--.*?-->", "", raw, flags=re.S)   # Tabler lleva metadatos en un comentario
    body = re.sub(r"<svg[^>]*>", "", raw, flags=re.S).replace("</svg>", "")
    # Tabler incluye un rectángulo invisible de 24x24 (stroke="none") para alinear: fuera.
    elements = [e for e in ELEMENT.finditer(body) if 'stroke="none"' not in e.group(0)]
    x, y, w, h = bbox
    scale = TARGET / max(w, h)
    cx, cy = x + w / 2, y + h / 2
    out = []
    for i, m in enumerate(elements):
        tag, attrs = m.group(1), re.sub(r"\s+", " ", m.group(2)).strip()
        if i in gold:
            attrs += f' stroke="{GOLD}"'
        out.append(f"<{tag} {attrs}/>")
    return (
        f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 32 32" width="32" height="32" '
        f'fill="none" stroke="{WHITE}" stroke-width="{STROKE}" stroke-linecap="round" '
        f'stroke-linejoin="round">'
        f'<g transform="translate(16 16) scale({scale:.4f}) translate({-cx:.3f} {-cy:.3f})" '
        f'stroke-width="{STROKE / scale:.4f}">'
        + "".join(out)
        + "</g></svg>\n"
    )


def convert(source, gold):
    """`source` = "biblioteca/nombre" dentro de iconos_fuente (p. ej. "lucide/beef")."""
    raw = open(os.path.join(SOURCES, source + ".svg"), encoding="utf-8").read()
    return build_svg(raw, BBOX[source], gold)


if __name__ == "__main__":
    dst = sys.argv[1]
    os.makedirs(dst, exist_ok=True)
    for pack_name, (source, gold) in MAP.items():
        open(os.path.join(dst, pack_name + ".svg"), "w", encoding="utf-8").write(convert(source, gold))
    print(f"{len(MAP)} iconos -> {dst}")
