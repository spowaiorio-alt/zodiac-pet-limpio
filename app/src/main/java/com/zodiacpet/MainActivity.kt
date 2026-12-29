
package com.zodiacpet

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.view.Gravity
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val requestOverlayCode = 501

    private lateinit var statsText: TextView
    private lateinit var nameInput: EditText
    private lateinit var rewardText: TextView
    private lateinit var inventoryText: TextView
    private lateinit var walletText: TextView
    private lateinit var personalityText: TextView
    private lateinit var miniGameText: TextView
    private lateinit var missionText: TextView
    private lateinit var achievementText: TextView
