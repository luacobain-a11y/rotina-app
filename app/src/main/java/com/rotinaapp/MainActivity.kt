package com.rotinaapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val Rosa = Color(0xFFE98FB3)
private val RosaClaro = Color(0xFFFFF4F8)
private val AzulAgua = Color(0xFF76D7D2)
private val Verde = Color(0xFF69B578)
private val Texto = Color(0xFF34343A)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val preferencias = getSharedPreferences("rotina_perfil", Context.MODE_PRIVATE)
        val perfilExiste = preferencias.getBoolean("perfil_criado", false)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = RosaClaro
                ) {
                    if (perfilExiste) {
                        DashboardInicial()
                    } else {
                        CadastroScreen()
                    }
                }
            }
        }
    }
}

@Composable
fun CadastroScreen() {

    val context = LocalContext.current

    var nome by remember { mutableStateOf("") }
    var nascimento by remember { mutableStateOf("") }
    var altura by remember { mutableStateOf("") }
    var peso by remember { mutableStateOf("") }

    var mensagemErro by remember { mutableStateOf("") }

    val idade = calcularIdade(nascimento)
    val pesoNumero = peso.replace(",", ".").toDoubleOrNull()
    val alturaNumero = altura.replace(",", ".").toDoubleOrNull()

    val imc = if (
        pesoNumero != null &&
        alturaNumero != null &&
        alturaNumero > 0
    ) {
        pesoNumero / (alturaNumero * alturaNumero)
    } else {
        null
    }

    val agua = if (pesoNumero != null) {
        pesoNumero * 35
    } else {
        null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RosaClaro)
            .padding(horizontal = 24.dp, vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Rotina+",
            fontSize = 38.sp,
            fontWeight = FontWeight.Bold,
            color = Rosa
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Sua rotina. Seu progresso. Você. 🌸",
            fontSize = 16.sp,
            color = Texto
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Vamos começar?",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Texto
        )

        Text(
            text = "Conte um pouquinho sobre você.",
            fontSize = 15.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = nome,
            onValueChange = {
                nome = it
                mensagemErro = ""
            },
            label = { Text("Nome") },
            placeholder = { Text("Como podemos te chamar?") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = nascimento,
            onValueChange = {
                nascimento = formatarData(it)
                mensagemErro = ""
            },
            label = { Text("Data de nascimento") },
            placeholder = { Text("DD/MM/AAAA") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth()
        ) {

            OutlinedTextField(
                value = altura,
                onValueChange = {
                    altura = it
                    mensagemErro = ""
                },
                label = { Text("Altura") },
                placeholder = { Text("Ex.: 160") },
                suffix = { Text("cm") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            OutlinedTextField(
                value = peso,
                onValueChange = {
                    peso = it
                    mensagemErro = ""
                },
                label = { Text("Peso") },
                placeholder = { Text("Ex.: 70") },
                suffix = { Text("kg") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                shape = RoundedCornerShape(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (imc != null && agua != null) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                InfoCard(
                    titulo = "IMC",
                    valor = String.format(Locale.US, "%.1f", imc),
                    modifier = Modifier.weight(1f)
                )

                InfoCard(
                    titulo = "Água",
                    valor = "${agua.toInt()} ml",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (idade != null) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Você tem $idade anos 💕",
                color = AzulAgua,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (mensagemErro.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = mensagemErro,
                color = Color(0xFFD64545),
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {

                if (
                    nome.isBlank() ||
                    nascimento.length != 10 ||
                    alturaNumero == null ||
                    pesoNumero == null ||
                    alturaNumero <= 0 ||
                    pesoNumero <= 0 ||
                    idade == null
                ) {
                    mensagemErro = "Preencha todos os campos corretamente."
                    return@Button
                }

                val alturaMetros = alturaNumero / 100.0
                val imcCalculado = pesoNumero / (alturaMetros * alturaMetros)
                val aguaCalculada = pesoNumero * 35

                context.getSharedPreferences(
                    "rotina_perfil",
                    Context.MODE_PRIVATE
                )
                    .edit()
                    .putBoolean("perfil_criado", true)
                    .putString("nome", nome)
                    .putString("nascimento", nascimento)
                    .putFloat("altura", alturaNumero.toFloat())
                    .putFloat("peso", pesoNumero.toFloat())
                    .putFloat("imc", imcCalculado.toFloat())
                    .putInt("agua_meta", aguaCalculada.toInt())
                    .apply()

                (context as? ComponentActivity)?.recreate()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Rosa
            )
        ) {
            Text(
                text = "Começar minha rotina 🌸",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Seus dados ficam salvos neste aparelho.",
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}

@Composable
fun InfoCard(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(
                color = Color.White,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = titulo,
            fontSize = 13.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = valor,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Texto
        )
    }
}

@Composable
fun DashboardInicial() {

    val context = LocalContext.current
    val preferencias = context.getSharedPreferences(
        "rotina_perfil",
        Context.MODE_PRIVATE
    )

    val nome = preferencias.getString("nome", "") ?: ""
    val peso = preferencias.getFloat("peso", 0f)
    val agua = preferencias.getInt("agua_meta", 0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RosaClaro)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "Olá, $nome! 🌸",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Texto
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Vamos cuidar de você hoje?",
            fontSize = 17.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(30.dp))

        InfoCard(
            titulo = "Peso atual",
            valor = String.format(Locale.US, "%.1f kg", peso),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        InfoCard(
            titulo = "Meta diária de água",
            valor = "$agua ml",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Seu calendário ficará aqui 📅",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = AzulAgua
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Estamos preparando seu Dashboard.",
            color = Color.Gray
        )

        Spacer(modifier = Modifier.weight(1f))

        TextButton(
            onClick = {
                context.getSharedPreferences(
                    "rotina_perfil",
                    Context.MODE_PRIVATE
                )
                    .edit()
                    .clear()
                    .apply()

                (context as? ComponentActivity)?.recreate()
            }
        ) {
            Text(
                text = "Apagar perfil de teste",
                color = Color.Gray
            )
        }
    }
}

fun formatarData(valor: String): String {

    val numeros = valor.filter { it.isDigit() }.take(8)

    return when {
        numeros.length <= 2 -> numeros
        numeros.length <= 4 ->
            numeros.substring(0, 2) + "/" +
                    numeros.substring(2)

        else ->
            numeros.substring(0, 2) + "/" +
                    numeros.substring(2, 4) + "/" +
                    numeros.substring(4)
    }
}

fun calcularIdade(data: String): Int? {

    if (data.length != 10) return null

    return try {

        val formato = SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        )

        formato.isLenient = false

        val nascimento = formato.parse(data) ?: return null

        val hoje = Calendar.getInstance()
        val dataNascimento = Calendar.getInstance()

        dataNascimento.time = nascimento

        var idade =
            hoje.get(Calendar.YEAR) -
                    dataNascimento.get(Calendar.YEAR)

        if (
            hoje.get(Calendar.DAY_OF_YEAR) <
            dataNascimento.get(Calendar.DAY_OF_YEAR)
        ) {
            idade--
        }

        if (idade < 0 || idade > 130) {
            null
        } else {
            idade
        }

    } catch (e: Exception) {
        null
    }
}
