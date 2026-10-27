package com.nalix.servigarantia.ui.componentes

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.VisualTransformation
import com.nalix.servigarantia.ui.theme.FormaCampo

@Composable
fun CampoTextoServi(
    valor: String,
    alCambiar: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    sugerencia: String? = null,
    error: String? = null,
    habilitado: Boolean = true,
    unaLinea: Boolean = true,
    lineasMinimas: Int = 1,
    iconoInicial: (@Composable () -> Unit)? = null,
    iconoFinal: (@Composable () -> Unit)? = null,
    transformacionVisual: VisualTransformation = VisualTransformation.None,
    opcionesTeclado: KeyboardOptions = KeyboardOptions.Default,
    accionesTeclado: KeyboardActions = KeyboardActions.Default
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        modifier = modifier.fillMaxWidth(),
        enabled = habilitado,
        singleLine = unaLinea,
        minLines = if (unaLinea) 1 else lineasMinimas,
        shape = FormaCampo,
        label = { Text(etiqueta) },
        placeholder = sugerencia?.let { texto -> { Text(texto) } },
        supportingText = error?.let { mensaje -> { Text(mensaje) } },
        isError = !error.isNullOrBlank(),
        leadingIcon = iconoInicial,
        trailingIcon = iconoFinal,
        visualTransformation = transformacionVisual,
        keyboardOptions = opcionesTeclado,
        keyboardActions = accionesTeclado,
        textStyle = MaterialTheme.typography.bodyLarge,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            disabledBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
            errorBorderColor = MaterialTheme.colorScheme.error,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            cursorColor = MaterialTheme.colorScheme.primary
        )
    )
}