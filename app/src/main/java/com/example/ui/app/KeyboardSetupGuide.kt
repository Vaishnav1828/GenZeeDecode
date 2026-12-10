package com.example.ui.app

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.KeyboardSetupStatus

@Composable
fun KeyboardSetupGuide(
    status: KeyboardSetupStatus,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "KEYBOARD SETUP",
            color = Color(0xFF8B5CF6),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        // STEP 1: Enable Keyboard in Settings
        Card(
            modifier = Modifier.fillMaxWidth().testTag("setup_step_1_card"),
            colors = CardDefaults.cardColors(
                containerColor = if (status.isKeyboardEnabled) Color(0xFF192520) else Color(0xFF1E1B2E)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (status.isKeyboardEnabled) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (status.isKeyboardEnabled) Color(0xFF4ADE80) else Color(0xFFA59EC2),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Step 1: Enable GenzDecode",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (status.isKeyboardEnabled) "Keyboard enabled in system" else "Turn on GenzDecode in settings",
                            color = if (status.isKeyboardEnabled) Color(0xFF4ADE80) else Color(0xFFA59EC2),
                            fontSize = 12.sp
                        )
                    }
                }

                Button(
                    onClick = {
                        val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (status.isKeyboardEnabled) Color(0xFF2E3D34) else Color(0xFF7C3AED)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("enable_keyboard_button")
                ) {
                    Text(
                        text = if (status.isKeyboardEnabled) "Settings" else "Enable",
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }
            }
        }

        // STEP 2: Set GenzDecode as Default
        Card(
            modifier = Modifier.fillMaxWidth().testTag("setup_step_2_card"),
            colors = CardDefaults.cardColors(
                containerColor = if (status.isDefaultKeyboard) Color(0xFF192520) else Color(0xFF1E1B2E)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (status.isDefaultKeyboard) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (status.isDefaultKeyboard) Color(0xFF4ADE80) else Color(0xFFA59EC2),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Step 2: Switch to Keyboard",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (status.isDefaultKeyboard) "Active as default keyboard" else "Select GenzDecode as input method",
                            color = if (status.isDefaultKeyboard) Color(0xFF4ADE80) else Color(0xFFA59EC2),
                            fontSize = 12.sp
                        )
                    }
                }

                Button(
                    onClick = {
                        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                        imm?.showInputMethodPicker()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (status.isDefaultKeyboard) Color(0xFF2E3D34) else Color(0xFF7C3AED)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("switch_keyboard_button")
                ) {
                    Text(
                        text = if (status.isDefaultKeyboard) "Switch" else "Select",
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}
