package br.com.fiap.fluxo.frontend.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.fiap.fluxo.frontend.ui.theme.FluxoCard
import br.com.fiap.fluxo.frontend.ui.theme.FluxoGreenDark
import br.com.fiap.fluxo.frontend.ui.theme.FluxoInk
import br.com.fiap.fluxo.frontend.ui.theme.FluxoMuted
import br.com.fiap.fluxo.frontend.ui.theme.FluxoYellow

@Composable
fun AuthScreen(
    isRegistering: Boolean,
    busy: Boolean,
    onSubmit: (String, String) -> Unit,
    onRegister: (String, String, String) -> Unit,
    onToggle: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 26.dp).padding(vertical = 42.dp),
        verticalArrangement = Arrangement.Center
    ) {
        BrandMark()
        Spacer(Modifier.height(34.dp))
        Text(
            if (isRegistering) "Sua cidade,\nmais perto." else "A cidade flui\nmelhor com você.",
            style = MaterialTheme.typography.displaySmall,
            color = FluxoInk
        )
        Spacer(Modifier.height(12.dp))
        Text(
            if (isRegistering) "Crie sua conta para acompanhar os serviços públicos."
            else "Consulte unidades, retire sua senha e acompanhe a fila.",
            style = MaterialTheme.typography.bodyLarge,
            color = FluxoMuted
        )
        Spacer(Modifier.height(28.dp))

        if (isRegistering) {
            AuthField(name, { name = it }, "Nome completo")
            Spacer(Modifier.height(12.dp))
        }
        AuthField(email, { email = it }, "E-mail", KeyboardType.Email)
        Spacer(Modifier.height(12.dp))
        AuthField(password, { password = it }, "Senha", KeyboardType.Password)
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                if (isRegistering) onRegister(name, email, password)
                else onSubmit(email, password)
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = FluxoGreenDark)
        ) {
            Text(
                if (isRegistering) "Criar minha conta" else "Entrar",
                fontWeight = FontWeight.SemiBold
            )
        }
        TextButton(onClick = onToggle, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Text(
                if (isRegistering) "Já tem uma conta? Entrar"
                else "Ainda não tem conta? Cadastre-se",
                color = FluxoGreenDark
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Atendimento público mais simples, transparente e previsível.",
            style = MaterialTheme.typography.bodyMedium,
            color = FluxoMuted
        )
    }
}

@Composable
private fun BrandMark() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(42.dp).background(FluxoGreenDark, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("f", color = FluxoCard, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Text("fluxo", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = FluxoInk)
        Spacer(Modifier.width(8.dp))
        Box(Modifier.size(7.dp).background(FluxoYellow, CircleShape))
    }
}

@Composable
private fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp)
    )
}
