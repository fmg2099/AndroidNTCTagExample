package com.example.nfccredentials

import android.nfc.NfcAdapter
import android.nfc.tech.NfcA
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private val nfcAdapter: NfcAdapter? by lazy { NfcAdapter.getDefaultAdapter(this) }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val labelError: TextView = findViewById(R.id.labelError)

        //comprobamos que el dispostivo soporta NFC
        if(nfcAdapter == null)
            labelError.text = getString(R.string.nfc_na)
        else {
            //el operador !! le dice al compilador que la variable nunca será nula
            if(!nfcAdapter!!.isEnabled) {
                labelError.text = getString(R.string.nfc_turnon)
            }
            else
            {
                labelError.text = getString(R.string.nfc_ok)

            }
        }



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    //funcion manejadora o handler cuando se detecta un NFC
    private fun writeNdefTag(tag: android.nfc.Tag, text: String) {
        val ndefRecord = android.nfc.NdefRecord.createTextRecord("en", text)
        val ndefMessage = android.nfc.NdefMessage(arrayOf(ndefRecord))

        //o si queremos enviar bytes directos
        //val ndefRecord = android.nfc.NdefRecord.createMime(
        //    "text/plain",
        //    text.toByteArray(Charsets.UTF_8)
        //)

        try {
            val ndef = android.nfc.tech.Ndef.get(tag)

            if (ndef != null) {
                ndef.connect()
                if (ndef.isWritable) {
                    ndef.writeNdefMessage(ndefMessage)
                    // actualizar label de datos
                    //runOnUiThread { labelDato.text = "Tag escrito con éxito" }
                    //o mejor mostrar un toast
                    Toast.makeText(this, getString(R.string.nfc_on_write), Toast.LENGTH_SHORT).show()
                }
                ndef.close()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /*
        onNewIntent es llamado cuando se detecta un NFC
     */
    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)

        // comprobar si el Intent viene por haber detectado un NFC
        if (NfcAdapter.ACTION_TAG_DISCOVERED == intent.action ||
            NfcAdapter.ACTION_NDEF_DISCOVERED == intent.action) {

            // Extract the physical Tag object from the intent
            val tag = intent.getParcelableExtra<android.nfc.Tag>(NfcAdapter.EXTRA_TAG)

            if (tag != null) {
                // CALL THE WRITE FUNCTION
                writeNdefTag(tag, "Hello from Android!")
            }
        }
    }

    /*
        onresume es llamado cuando la app ocupa la pantalla o "foreground"
     */
    override fun onResume() {
        super.onResume()
        // Preparar el Intent que abre a esta Activity
        val intent = android.content.Intent(this, javaClass).addFlags(android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val pendingIntent = android.app.PendingIntent.getActivity(this, 0, intent, android.app.PendingIntent.FLAG_MUTABLE)

        // para que android abra esta activity cuando se detecte un NFC
        nfcAdapter?.enableForegroundDispatch(this, pendingIntent, null, null)
    }

    /*
        onresume es llamado cuando la app se va al "background"
     */
    override fun onPause() {
        super.onPause()
        // Desactivar el handler de NFC mediante esta Activity
        nfcAdapter?.disableForegroundDispatch(this)
    }
}