package org.ivansola.minutricion

import org.ivansola.minutricion.ui.components.FoodIcons
import org.junit.Assert.assertEquals
import org.junit.Test

/** Nombres reales que salían con el icono equivocado, y el que les toca. */
class IconRulesTest {

    private fun check(expected: Int, vararg names: String) = names.forEach { name ->
        assertEquals(name, expected, FoodIcons.resFor(name))
    }

    @Test
    fun loQueSeVeEnLaLista() {
        check(R.drawable.food_tortitas, "Tortitas Milho", "Tortitas de maíz con chocolate")
        check(R.drawable.food_bebidas, "Bebida de canela y limón")
        check(R.drawable.food_quesos, "Lonchas de queso (Milbona)")
    }

    @Test
    fun ganaLoQueEsNoLoQueLleva() {
        check(R.drawable.food_postres, "Natilla con sorpresa de chocolate")
        check(R.drawable.food_galletas, "Galleta Cookie&Cream Nocilla", "Chocogalleta MILKA", "Galletas de avena")
        check(R.drawable.food_tarta, "Bizcocho con pepitas de chocolate")
        check(R.drawable.food_donut, "Donuts sabor fresa")
        check(R.drawable.food_panaderia, "Masa de hojaldre")
        check(R.drawable.food_pan_molde, "Pan de molde sésamo y lino")
        check(R.drawable.food_untables, "Paté de atún", "Crema de avellanas con cookies")
        check(R.drawable.food_yogurt, "Yogur griego con miel", "Yogur sabor galleta")
        check(R.drawable.food_helado_tarrina, "Sorbete de limón tarrina 1 litro")
        check(R.drawable.food_helados, "Helado barrita TWIX")
        check(R.drawable.food_preparados, "Croquetas de hongos", "Croquetas de jamón")
        check(R.drawable.food_aceitunas, "Aceitunas rellenas de anchoa")
        check(R.drawable.food_cereales, "Porridge de Arroz Proteico - Speculoos")
    }

    @Test
    fun ingredienteYSabor() {
        check(R.drawable.food_embutidos, "Salchichón de pavo")
        check(R.drawable.food_pescado, "Lomo de bacalao")
        check(R.drawable.food_salsas, "Crema balsámica de Módena")
        check(R.drawable.food_cafe, "Achicoria soluble")
        check(R.drawable.food_granos, "Espelta Grano Bio (Drasanvi)")
        check(R.drawable.food_infantil, "Galletas infantiles desde 6 meses", "Tarrito de merluza con verduras")
        check(R.drawable.food_suplementos, "Gominolas de Ashwagandha (60 gominolas)")
        check(R.drawable.food_barrita, "BOX 6 RACE DAY BAR BCAA - Barrita Energética Vegana",
            "Zero Choclite - Chocolate con Leche y Crema de Avellanas - Barrita Zero Choclite")
        check(R.drawable.food_pasta, "Macarrones con atún en salsa de tomate Carretilla",
            "Pasta con salmón salvaje y salsa de hierbas aromáticas")
        check(R.drawable.food_untables, "Pasta de almendra Hacendado")
        check(R.drawable.food_preparados, "Empanada hojaldre de carne")
        check(R.drawable.food_pollo, "Filetes de pollo empanado El Mercado")
        check(R.drawable.food_quesos, "Queso rallado filatto especial pasta El Caserío 80 g.")
        check(R.drawable.food_proteina, "Impact Whey Isolate Milkshake Helado de Vainilla")
        check(R.drawable.food_instantanea, "Fideos orientales clásicos Yatekomo Gallina Blanca")
        check(R.drawable.food_galletas, "Pastas de té Dulcesol")
        check(R.drawable.food_chocolates, "Chocolate negro para postres sin azúcares añadidos")
        check(R.drawable.food_hamburguesas, "Hamburguesa de vacuno con cecina El Mercado 300 g")
        check(R.drawable.food_semillas, "Pipas sabor bacon Baconeras Grefusa 165 g.")
        check(R.drawable.food_salsas, "Vinagre balsámico de Módena edición dorada BORGES, botella 25 cl")
        check(R.drawable.food_panaderia, "Sobao pasiego grande EROSKI")
        check(R.drawable.food_pasta, "Hélices vegetales Dia Al Diante 1 Kg")
        check(R.drawable.food_aceitunas, "Alcaparras en vinagre FRAGATA, frasco 99 g")
        check(R.drawable.food_proteina, "100% Proteína de soja - Chocolate (Prozis)",
            "Proteína de soja aislada 2.0 Soy Protein Isolate Chai Tea Latte Kg (Essential Series)")
        check(R.drawable.food_pulpo, "Trozos de calamar en salsa marinera Classic Carrefour")
        check(R.drawable.food_baguette, "Barra grande EROSKI, 330 g")
        check(R.drawable.food_barrita, "Barra de cereales con chocolate")
        check(R.drawable.food_untables, "NaturGreen Paté Nature Bio 125 g")
        check(R.drawable.food_panes, "Pan blanco sin corteza EROSKI, paquete 700 g")
        check(R.drawable.food_snacks, "Corteza de jamón natural 110 g")
        check(R.drawable.food_te, "Hinojo en bolsitas Pompadour 20 ud.")
        check(R.drawable.food_chocolates, "Maíz frito barbacoa bañado en chocolate negro Mr. Corn")
    }

    @Test
    fun iconosNuevos() {
        check(R.drawable.food_cerveza, "Cerveza Mahou 5 Estrellas 50 cl", "Cerveza tostada 0,0% alcohol Dia Ramblers 33 cl")
        check(R.drawable.food_alcohol, "Vino tinto joven D.O. Rioja 75 cl")
        check(R.drawable.food_zumo, "Zumo de naranja recién exprimido con pulpa botella 1 l.")
        check(R.drawable.food_te, "Infusión con tomillo y menta en bolsitas", "Té verde matcha 20 bolsitas")
        check(R.drawable.food_cafe, "Café molido natural BONKA, paquete 250 g")
        check(R.drawable.food_pizza, "Pizza Ristorante pollo DR.OETKER, caja 355 g")
        check(R.drawable.food_postres, "Flan de huevo", "Postre de trufa LA LECHERA, pack 2x125 g")
        check(R.drawable.food_embutidos, "Chorizo picante artesano IRURA", "Salchichas Frankfurt PICKEN")
        check(R.drawable.food_cerdo, "Jamón curado gran reserva en lonchas Nico 90 g")
        check(R.drawable.food_fiambres, "Jamón cocido extra Campofrío", "Jamón de pavo mini EROSKI",
            "Mortadela con Aceitunas al Corte (Campofrío)")
        check(R.drawable.food_mejillon, "Mejillones cocidos en su jugo Aguinamar 1 Kg")
        check(R.drawable.food_alcohol, "Vino generoso Cortijo Ceret D.O. Manzanilla-Sanlúcar de Barrameda 75 cl.")
        check(R.drawable.food_te, "Infusión de anís estrellado 20 bolsitas")
    }

    @Test
    fun laCategoriaCedeAnteAlgoMasConcreto() {
        fun cat(expected: Int, name: String, category: String) =
            assertEquals("$name [$category]", expected, FoodIcons.resFor(name, category = category))
        cat(R.drawable.food_proteina, "100% Real Whey Protein - Vainilla", "Suplementos")
        cat(R.drawable.food_cerveza, "Cerveza Mahou clásica lata 50 cl.", "Bebidas alcohólicas")
        cat(R.drawable.food_galletas, "Galletas Digestive Avena", "Dulces")
        cat(R.drawable.food_tortitas, "Tortitas de arroz", "Cereales")
        // de otra familia: manda la categoría que eligió el usuario
        cat(R.drawable.food_suplementos, "Chocolate negro 85%", "Suplementos")
        cat(R.drawable.food_leche, "Galletas María", "Leche")
        // "Otros" no dice nada
        cat(R.drawable.food_pizza, "Pizza barbacoa", "Otros")
    }

    @Test
    fun alimentoConcreto() {
        // los que más usas
        check(R.drawable.food_tomate, "Tomate frito mediterráneo con aceite de oliva virgen extra (Helios)", "Tomate Frito (Helios)")
        check(R.drawable.food_salsas, "Ketchup Zero (Hacendado)")
        check(R.drawable.food_arroz, "Arroz blanco cocido")
        check(R.drawable.food_platano, "Plátano")
        check(R.drawable.food_conserva, "Atún al natural")
        check(R.drawable.food_gominolas, "Xuxes Top Ten (Hacendado)")
        check(R.drawable.food_polo, "Polo de limón (Dulcesol)", "Surtido polos (Dulcesol)")
        check(R.drawable.food_chips, "Patatas Fritas Sabor receta Campesinas (totas gourmet)")
        check(R.drawable.food_donut, "Rosco Sabor Anis (El Cartujano)")
        check(R.drawable.food_omega, "Ultra Omega-3 TG (HSN)")
        // frutas y verduras
        check(R.drawable.food_fresa, "Fresas")
        check(R.drawable.food_citricos, "Naranjas de zumo")
        check(R.drawable.food_uvas, "Uvas blancas sin pepitas")
        check(R.drawable.food_arandanos, "Arándanos")
        check(R.drawable.food_pina, "Piña en rodajas")
        check(R.drawable.food_aguacate, "Aguacate")
        check(R.drawable.food_setas, "Champiñones laminados")
        check(R.drawable.food_zanahoria, "Zanahoria rallada")
        check(R.drawable.food_lechuga, "Lechuga iceberg")
        check(R.drawable.food_maiz, "Maíz dulce")
        // resto
        check(R.drawable.food_miel, "Miel de flores")
        check(R.drawable.food_mantequilla, "Mantequilla sin sal")
        check(R.drawable.food_bacon, "Bacon ahumado en lonchas")
        check(R.drawable.food_pulpo, "Pulpo cocido")
        check(R.drawable.food_magdalena, "Magdalenas de aceite")
        check(R.drawable.food_tortitas_americanas, "Tortitas americanas")
        check(R.drawable.food_sal, "Sal marina")
        check(R.drawable.food_licores, "Whisky escocés 70 cl")
        check(R.drawable.food_cava, "Cava brut nature 75 cl")
        check(R.drawable.food_agua, "Agua mineral natural 1,5 l")
        // la familia manda: el sabor no cambia lo que es
        check(R.drawable.food_yogurt, "Yogur de fresa")
        check(R.drawable.food_zumo, "Zumo de naranja")
        check(R.drawable.food_untables, "Mermelada de fresa")
        check(R.drawable.food_salsas, "Mostaza de miel MAILLE, frasco 230 g")
        check(R.drawable.food_galletas, "Barquillos Barqui Limón (Gullón)")
        check(R.drawable.food_suplementos, "Collmar Magnesio Limón 300 g Drasanvi")
        check(R.drawable.food_te, "Jengibre de limón POMPADUR, caja 20 unid.")
        check(R.drawable.food_suplementos, "Impact Hydrate | Chupa Chups (Myprotein)")
        check(R.drawable.food_piruleta, "Caramelo con palo varios sabores Chupa Chups 1 unidad")
        check(R.drawable.food_chocolates, "Bombones de licor EROSKI, bolsa 130 g")
        check(R.drawable.food_snacks, "Gusanitos de maíz ecológico SMILEAT, bolsa 38 g")
        check(R.drawable.food_dulces, "Pastillas de miel para chupar FARINGEDOL, caja 20 uds")
        check(R.drawable.food_frutos_secos, "Almendras tostadas con piel sin sal Dia Naturmundo 200 g")
        check(R.drawable.food_aceites, "NaturGreen Aceite de Aguacate 250 ml")
        check(R.drawable.food_conserva, "Ventresca de bonito del norte aceite de oliva ORTIZ, lata 110 g")
        check(R.drawable.food_suplementos, "Amino Prime - Limón (Prozis)")
        check(R.drawable.food_huevo, "Claras de Huevo (Vitobest)")
        // con la tilde como carácter aparte (i + U+0301), como llega de algunas tiendas
        check(R.drawable.food_proteina, "Proteína de Huevo (Vitobest)")
    }
}
