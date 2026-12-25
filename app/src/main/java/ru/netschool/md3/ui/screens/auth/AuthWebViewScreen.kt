package ru.netschool.md3.ui.screens.auth

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.launch
import ru.netschool.md3.data.AuthStore
import ru.netschool.md3.data.api.NetSchoolApi
import ru.netschool.md3.data.api.NetSchoolConfig
import ru.netschool.md3.data.model.RegionEndpoint

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun AuthWebViewScreen(
    endpoint: RegionEndpoint,
    api: NetSchoolApi,
    authStore: AuthStore,
    onBack: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var isExchanging by remember { mutableStateOf(false) }
    var pageLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    val loginUrl = remember(endpoint.url) { NetSchoolConfig.buildLoginUrl(endpoint.url) }

    fun handleDeeplink(uri: Uri) {
        val pincode = uri.getQueryParameter("pincode")
            ?: uri.getQueryParameter("device_code")
            ?: uri.getQueryParameter("code")
        if (pincode.isNullOrBlank()) {
            error = "Не найден код авторизации в ответе"
            return
        }
        if (isExchanging) return
        isExchanging = true
        scope.launch {
            authStore.saveEndpoint(
                serverId = endpoint.serverId,
                serverName = endpoint.name,
                serverUrl = endpoint.url,
                modulePortfolio = endpoint.modulePortfolio,
                moduleReferences = endpoint.moduleReferences,
                moduleSchoolFood = endpoint.moduleSchoolFood
            )
            api.exchangeDeviceCode(pincode)
                .onSuccess {
                    api.initialize()
                    api.getStudents().onSuccess { students ->
                        students.firstOrNull()?.let { authStore.saveStudentId(it.effectiveId) }
                    }
                    onAuthSuccess()
                }
                .onFailure {
                    error = "Ошибка авторизации: ${it.localizedMessage}"
                    isExchanging = false
                }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(endpoint.name, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (pageLoading || isExchanging) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            error?.let { msg ->
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }
            if (isExchanging) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Text("Завершаем вход...", modifier = Modifier.padding(top = 12.dp))
                    }
                }
            } else {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        WebView(context).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val url = request?.url ?: return false
                                    if (url.scheme.equals(NetSchoolConfig.DEEPLINK_SCHEME, ignoreCase = true)) {
                                        handleDeeplink(url)
                                        return true
                                    }
                                    return false
                                }

                                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                                    pageLoading = true
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    pageLoading = false
                                }
                            }
                            loadUrl(loginUrl)
                        }
                    }
                )
            }
        }
    }
}
