package com.example.locationbasics

import android.Manifest
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.locationbasics.ui.theme.LocationBasicsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: LocationViewModel=viewModel()
            LocationBasicsTheme {
                // Yahan future me LocationDisplay call karenge
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding(), color = MaterialTheme.colorScheme.background
                ) {
                    myapp(viewModel)
                }
            }
        }
    }
}

@Composable
fun myapp(viewModel: LocationViewModel) {
    val context = LocalContext.current
    val locationutils = LocationUtils(context = context)
    LocationDisplay(locationUtils = locationutils,context = context,viewModel)
}

@Composable
fun LocationDisplay(
    locationUtils: LocationUtils,
    context: Context,
    viewModel: LocationViewModel,

    ) {
    val location=viewModel.location.value
    val address=location?.let {
        locationUtils.reverseGeocodeLocation(location)
    }
    // Permission popup launcher create kar rahe hain
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions -> // Ye tab chalega jab user popup me Allow/Deny karega

            // Agar dono permissions allow ho gayi
            if (permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                && permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true

            ) {
                locationUtils.RequestUpdateLocation(viewModel)
                // ✅ Yahan aap actual location ka kaam start kar sakte ho
            } else {
                // ❌ User ne deny kiya ya Don't Ask Again kiya

                // Check kar rahe hain kya rationale dikhana chahiye (simple deny case)
                val rationaleRequired = ActivityCompat.shouldShowRequestPermissionRationale(
                    context as MainActivity,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) ||
                        ActivityCompat.shouldShowRequestPermissionRationale(
                            context as MainActivity,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )

                if (rationaleRequired) {
                    // ❌ Simple deny (Without Don't Ask Again)
                    // Matlab popup agle bar fir show ho sakta hai
                    Toast.makeText(
                        context,
                        "Location permission is required for this feature",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    // ❌ Deny + Don't Ask Again
                    // Matlab ab popup dobara nahi aayega, sirf settings se enable hoga
                    Toast.makeText(
                        context,
                        "Locatoin permission is requird please enable it feom settings",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        })

    // UI me button center me dikhana
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (location!=null){
            Text("Address:${location.longitude}${location.latitude}/n $address")
        }else{
            Text("Location not available"
            )}
        Button(onClick = {
            // Pehle check karo permission allow hai ya nahi
            if (locationUtils.hasLocationPermission(context)) {
                // ✅ Agar pehle se allow hai → direct location ka kaam kar lo
            } else {
                // ❌ Agar allow nahi hai → popup show karo
                requestPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )
                )
            }
        }) {
            Text(text = "Go To Location") // Button ka label
        }
    }
}
