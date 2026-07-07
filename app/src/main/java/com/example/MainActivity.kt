package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.PontoApp
import com.example.ui.PontoViewModel
import com.example.ui.theme.MyApplicationTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Initialize Firebase
    try {
      FirebaseApp.initializeApp(this)
      
      // Perform the Firestore connection test
      val db = FirebaseFirestore.getInstance()
      val dadosTeste = hashMapOf(
          "sistema" to "Ponto Digital Enterprise",
          "status" to "Firebase conectado",
          "tipo" to "teste_conexao",
          "criadoEm" to System.currentTimeMillis()
      )

      db.collection("teste_conexao")
          .add(dadosTeste)
          .addOnSuccessListener {
              Toast.makeText(this, "Firebase conectado com sucesso!", Toast.LENGTH_LONG).show()
          }
          .addOnFailureListener { erro ->
              Toast.makeText(this, "Erro Firebase: ${erro.message}", Toast.LENGTH_LONG).show()
          }
    } catch (e: Exception) {
      Toast.makeText(this, "Falha ao inicializar Firebase: ${e.message}", Toast.LENGTH_LONG).show()
    }

    setContent {
      MyApplicationTheme {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background
        ) {
          val viewModel: PontoViewModel = viewModel()
          PontoApp(viewModel = viewModel)
        }
      }
    }
  }
}

