package com.leandrorosa.espelho

import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var config: Config
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        config = Config(this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            fitsSystemWindows = true
        }
        status = TextView(this).apply { textSize = 16f }
        layout.addView(status)
        layout.addView(Switch(this).apply {
            text = "Encaminhar notificações"
            isChecked = config.enabled
            setOnCheckedChangeListener { _, v -> config.enabled = v }
        })
        fun button(label: String, action: () -> Unit) = layout.addView(Button(this).apply {
            text = label
            setOnClickListener { action() }
        })
        button("1. Permitir acesso às notificações") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        button("2. Escolher apps") { chooseApps() }
        button("3. Enviar código para o PC") {
            val intent = Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, config.code)
            startActivity(Intent.createChooser(intent, "Código de pareamento"))
        }
        button("4. Ajustes de bateria") {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
        button("Enviar teste") {
            Sender.send(config, "Espelho", "Teste", "Funcionou!")
        }
        button("Gerar novo código") {
            AlertDialog.Builder(this)
                .setMessage("O código atual deixa de funcionar. Continuar?")
                .setPositiveButton("Gerar") { _, _ -> config.newPairing() }
                .setNegativeButton("Cancelar", null)
                .show()
        }
        setContentView(ScrollView(this).apply { addView(layout) })
    }

    override fun onResume() {
        super.onResume()
        val listeners = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
        val me = ComponentName(this, NotifService::class.java)
        val granted = listeners.orEmpty().split(":")
            .any { ComponentName.unflattenFromString(it) == me }
        status.text = (if (granted) "Acesso às notificações: ativo" else "Acesso às notificações: pendente") +
            "\nApps escolhidos: ${config.apps.size}"
    }

    private fun chooseApps() {
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(launcher, 0)
            .map { it.activityInfo.packageName to it.loadLabel(packageManager).toString() }
            .distinctBy { it.first }
            .filter { it.first != packageName }
            .sortedBy { it.second.lowercase() }
        val selected = config.apps.toMutableSet()
        val checked = BooleanArray(apps.size) { apps[it].first in selected }
        AlertDialog.Builder(this)
            .setTitle("Apps encaminhados")
            .setMultiChoiceItems(apps.map { it.second }.toTypedArray(), checked) { _, i, on ->
                if (on) selected.add(apps[i].first) else selected.remove(apps[i].first)
            }
            .setPositiveButton("Salvar") { _, _ -> config.apps = selected; onResume() }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
