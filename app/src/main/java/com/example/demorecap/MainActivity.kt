package com.example.demorecap

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.demorecap.data.Player
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnAddPlayer = findViewById<Button>(R.id.btnAddPlayer)

        btnAddPlayer.setOnClickListener {
            showAddPlayerModal()
        }
    }

    private fun showAddPlayerModal(){
        var factory = LayoutInflater.from(this)
        val modalView: View = factory.inflate(R.layout.add_player,null);

        val dialog = AlertDialog.Builder(this)
            .setView(modalView)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val btnClose = modalView.findViewById<ImageButton>(R.id.btnClose)
        val btnSave = modalView.findViewById<Button>(R.id.btnSave)
        val etName = modalView.findViewById<EditText>(R.id.etPlayerName)
        val rgColors = modalView.findViewById<RadioGroup>(R.id.rgColors)


        btnClose.setOnClickListener {
            dialog.dismiss()
        }

        btnSave.setOnClickListener {
            val playerName = etName.text.toString()
            val selectedId = rgColors.checkedRadioButtonId

            if (playerName.isNotEmpty() && selectedId != -1){

                val colorName = when(selectedId) {
                    R.id.rdbtnred -> "Red"
                    R.id.rdbtnblue -> "Blue"
                    R.id.rdbtngreen -> "Green"
                    R.id.rdbtnwhite -> "White"
                    R.id.rdbtnblack -> "Black"
                    else -> "White"
                }
                val newPlayer = Player(playerName, colorName)
                savePlayer(newPlayer)

                Toast.makeText(this, "Added $playerName", Toast.LENGTH_SHORT).show()


                dialog.dismiss()
            } else {
                etName.error = "Please enter a name."
            }
        }

        dialog.show()
    }


    private fun savePlayer(player: Player){
        val sharedPreferences = getSharedPreferences("MTG_Prefs", MODE_PRIVATE)
        val gson = Gson()

        val currentPlayers = getSavedPlayers().toMutableList()
        currentPlayers.add(player)

        val jsonString = gson.toJson(currentPlayers)
        sharedPreferences.edit().putString("player_list", jsonString).apply()
    }

    private fun getSavedPlayers(): List<Player>{
        val sharedPreferences = getSharedPreferences("MTG_prefs", MODE_PRIVATE)
        val gson = Gson()
        val jsonString = sharedPreferences.getString("player_list",null) ?: return emptyList()

        val type = object : TypeToken<List<Player>>() {}.type
        return gson.fromJson(jsonString, type)
    }
    //TODO - Confirm if it really was saved
}