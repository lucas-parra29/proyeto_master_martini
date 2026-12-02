
package com.example.proyectomartini.ui.screens

data class TutorialMartini(
    val id: String,
    val titulo: String,
    val categoria: String,
    val objetivo: String,
    val producto: String,
    val pasos: List<String>
)

val tutorialesMartini = listOf(

    TutorialMartini(
        "arroz_con_leche",
        "Arroz con leche",
        "Pastelería",
        "Preparación de un postre cremoso con Orasì Bio Organic.",
        "Orasì Bio Organic",
        listOf(
            "Prepara y organiza los ingredientes.",
            "Observa la preparación y la incorporación de los ingredientes.",
            "Revisa la textura y presentación final."
        )
    ),

    TutorialMartini(
        "crema_brocoli",
        "Crema de brócoli",
        "Food Service",
        "Preparación de una crema de brócoli con Bravo Crem.",
        "Bravo Crem Cocina",
        listOf(
            "Prepara y limpia los ingredientes.",
            "Observa la elaboración y mezcla de la preparación.",
            "Comprueba la consistencia y presentación."
        )
    ),

    TutorialMartini(
        "fetuccini_setas",
        "Fetuccini con setas",
        "Food Service",
        "Preparación de pasta con setas y productos Orasì.",
        "Orasì Bio Organic",
        listOf(
            "Organiza la pasta y los ingredientes.",
            "Observa la preparación de las setas.",
            "Integra los ingredientes y revisa el resultado."
        )
    ),

    TutorialMartini(
        "gratin_papas",
        "Gratín de papas",
        "Food Service",
        "Preparación de papas gratinadas con Bravo Crem.",
        "Bravo Crem Cocina",
        listOf(
            "Prepara y corta las papas.",
            "Observa la incorporación de la crema.",
            "Revisa el gratinado y la presentación."
        )
    ),

    TutorialMartini(
        "helado_avellana",
        "Helado artesanal de avellana",
        "Heladería",
        "Elaboración de helado artesanal con base de avellana.",
        "Base para helado",
        listOf(
            "Organiza los ingredientes de la preparación.",
            "Observa la elaboración de la base del helado.",
            "Revisa la textura y el resultado final."
        )
    ),

    TutorialMartini(
        "helado_frutos_bosque",
        "Helado de frutos del bosque",
        "Heladería",
        "Preparación de helado artesanal de frutos del bosque.",
        "Base para helado",
        listOf(
            "Prepara los ingredientes.",
            "Observa el proceso de elaboración.",
            "Comprueba la textura y presentación."
        )
    ),

    TutorialMartini(
        "leche_asada",
        "Leche asada",
        "Pastelería",
        "Preparación de leche asada con Bravo Crem Azucarada.",
        "Bravo Crem Azucarada",
        listOf(
            "Prepara los ingredientes.",
            "Observa la mezcla y preparación.",
            "Revisa la cocción y el acabado."
        )
    ),

    TutorialMartini(
        "lomo_strogonoff",
        "Lomo strogonoff",
        "Food Service",
        "Preparación de lomo strogonoff con Bravo Crem Cocina.",
        "Bravo Crem Cocina",
        listOf(
            "Prepara y organiza los ingredientes.",
            "Observa la cocción del lomo y la preparación de la salsa.",
            "Comprueba la consistencia y presentación."
        )
    ),

    TutorialMartini(
        "panna_cotta",
        "Panna cotta",
        "Pastelería",
        "Preparación de panna cotta con Orasì Barista.",
        "Orasì Barista",
        listOf(
            "Prepara los ingredientes.",
            "Observa la elaboración de la mezcla.",
            "Revisa la textura y presentación final."
        )
    ),

    TutorialMartini(
        "pudin_chia",
        "Pudín de chía",
        "Pastelería",
        "Preparación de pudín de chía con Orasì Coco.",
        "Orasì Coco",
        listOf(
            "Organiza la chía y los ingredientes.",
            "Observa la preparación y mezcla.",
            "Comprueba la consistencia y presentación."
        )
    ),

    TutorialMartini(
        "torta_chocolate_avellana",
        "Torta de chocolate y avellana",
        "Chocolatería",
        "Preparación y presentación de una torta de chocolate y avellana.",
        "Caravella Deco",
        listOf(
            "Organiza los ingredientes y prepara la base.",
            "Observa el montaje y acabado de la torta.",
            "Revisa la decoración y presentación final."
        )
    )
)
