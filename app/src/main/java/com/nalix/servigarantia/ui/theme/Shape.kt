
package com.nalix.servigarantia.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

val FormasAplicacion = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

//Formas de componentes reutilizables
val FormaTarjeta: Shape = RoundedCornerShape(20.dp)
val FormaBoton: Shape = RoundedCornerShape(14.dp)
val FormaCampo: Shape = RoundedCornerShape(14.dp)
val FormaContenedorIcono: Shape = RoundedCornerShape(12.dp)
val FormaEtiqueta: Shape = RoundedCornerShape(percent = 50)
