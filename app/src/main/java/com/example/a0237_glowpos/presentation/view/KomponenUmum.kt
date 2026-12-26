package com.example.a0237_glowpos.presentation.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.a0237_glowpos.R
import com.example.a0237_glowpos.presentation.uicontroller.route.DestinasiNavigasi

// ===================== TOP BAR DENGAN TOMBOL KEMBALI =====================
// Halaman selain menu utama punya judul dan tombol kembali (SRS 4.1).
// Bentuk mengikuti prototype Figma: tombol bulat putih dan judul tebal
@Composable
fun TopBarKembali(
    judul: String,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimensionResource(R.dimen.padding_large),
                vertical = dimensionResource(R.dimen.padding_medium)
            )
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.size(40.dp)
        ) {
            IconButton(onClick = navigateUp) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.kembali)
                )
            }
        }
        Spacer(Modifier.width(dimensionResource(R.dimen.padding_medium)))
        Text(
            text = judul,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

// ===================== KARTU PUTIH =====================
// Wadah form berwarna putih dengan sudut membulat (prototype Figma)
@Composable
fun KartuPutih(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_besar)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            content = content
        )
    }
}

// ===================== KOLOM ISIAN =====================
// Label di atas kolom, pesan error di bawah kolom (UMUM-05)
@Composable
fun KolomIsian(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    pesanError: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    enabled: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
    onDone: () -> Unit = {}
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder) },
            isError = pesanError != null,
            supportingText = if (pesanError != null) {
                { Text(pesanError) }
            } else null,
            singleLine = true,
            enabled = enabled,
            visualTransformation = visualTransformation,
            trailingIcon = trailingIcon,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kecil)),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                errorContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// ===================== KOLOM PASSWORD =====================
// Kolom password dengan ikon mata untuk menampilkan/menyembunyikan (AUTH-14)
@Composable
fun KolomPassword(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    pesanError: String? = null,
    imeAction: ImeAction = ImeAction.Next,
    enabled: Boolean = true,
    onDone: () -> Unit = {}
) {
    var terlihat by rememberSaveable { mutableStateOf(false) }

    KolomIsian(
        label = label,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        pesanError = pesanError,
        keyboardType = KeyboardType.Password,
        imeAction = imeAction,
        enabled = enabled,
        visualTransformation = if (terlihat) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        trailingIcon = {
            IconButton(onClick = { terlihat = !terlihat }) {
                Icon(
                    imageVector = if (terlihat) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = stringResource(
                        if (terlihat) R.string.sembunyikan_password else R.string.tampilkan_password
                    )
                )
            }
        },
        onDone = onDone
    )
}

// ===================== TOMBOL UTAMA =====================
// Tombol hitam membulat penuh (prototype Figma). Nonaktif jika form belum
// valid (UMUM-05) dan menampilkan loading saat data dikirim (UMUM-02)
@Composable
fun TombolUtama(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    sedangMemuat: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled && !sedangMemuat,
        shape = CircleShape,
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.tinggi_tombol))
    ) {
        if (sedangMemuat) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Text(text = teks, style = MaterialTheme.typography.titleMedium)
        }
    }
}

// ===================== LOADING =====================
// Indikator loading saat data sedang dimuat (UMUM-02)
@Composable
fun TampilanMemuat(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
        Text(
            text = stringResource(R.string.memuat),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ===================== GAGAL + COBA LAGI =====================
// Pesan saat server tidak bisa dihubungi dan tombol "Coba Lagi" (UMUM-04)
@Composable
fun TampilanGagal(
    pesan: String,
    onCobaLagi: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_large)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
        TombolUtama(teks = stringResource(R.string.coba_lagi), onClick = onCobaLagi)
    }
}

// ===================== DIALOG KONFIRMASI =====================
// Dialog dengan tombol "Batal" dan "Ya" (SRS 4.1, SAFE-01, prototype Figma)
@Composable
fun DialogKonfirmasi(
    pesan: String,
    onYa: () -> Unit,
    onBatal: () -> Unit,
    sedangMemuat: Boolean = false
) {
    Dialog(onDismissRequest = { if (!sedangMemuat) onBatal() }) {
        Surface(
            shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_besar)),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))) {
                Text(
                    text = pesan,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                    Button(
                        onClick = onBatal,
                        enabled = !sedangMemuat,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(dimensionResource(R.dimen.tinggi_tombol))
                    ) {
                        Text(stringResource(R.string.batal), style = MaterialTheme.typography.titleMedium)
                    }
                    TombolUtama(
                        teks = stringResource(R.string.ya),
                        onClick = onYa,
                        sedangMemuat = sedangMemuat,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

// ===================== HALAMAN MENU SEMENTARA =====================
// Sementara dipakai untuk menu Kasir, Nota, dan Laporan supaya bottom
// navigation bar sudah bisa dicoba. Diganti satu per satu saat halamannya dibuat
@Composable
fun HalamanMenuSementara(
    menuAktif: DestinasiNavigasi,
    navigateToMenu: (DestinasiNavigasi) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        bottomBar = { BottomNavigasiBar(menuAktif = menuAktif, navigateToMenu = navigateToMenu) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(menuAktif.titleRes),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.halaman_belum_dibuat),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ===================== KOLOM PENCARIAN =====================
// Kolom cari dengan ikon kaca pembesar (prototype Figma), dipakai di
// Kategori, Produk, Kasir, Nota, dan Laporan
@Composable
fun KolomCari(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_sedang)),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        modifier = modifier.fillMaxWidth()
    )
}

// ===================== DAFTAR KOSONG =====================
// Pesan singkat saat daftar kosong atau pencarian tidak ditemukan (UMUM-03)
@Composable
fun TampilanKosong(
    pesan: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_large)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

// ===================== BADGE =====================
// Label kecil berbentuk kapsul, contoh badge kategori, "Stok menipis",
// dan "Stok habis" (PRD-04, prototype Figma)
@Composable
fun BadgeLabel(
    teks: String,
    warnaLatar: Color,
    warnaTeks: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(color = warnaLatar, shape = CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text = teks, style = MaterialTheme.typography.labelMedium, color = warnaTeks)
    }
}

// Badge stok: 0 -> "Stok habis", 1–5 -> "Stok menipis", di atas 5 tidak ada badge (PRD-04)
@Composable
fun BadgeStok(stok: Int, modifier: Modifier = Modifier) {
    when {
        stok == 0 -> BadgeLabel(
            teks = stringResource(R.string.label_stok_habis),
            warnaLatar = MaterialTheme.colorScheme.error,
            warnaTeks = MaterialTheme.colorScheme.onError,
            modifier = modifier
        )
        stok <= 5 -> BadgeLabel(
            teks = stringResource(R.string.label_stok_menipis),
            warnaLatar = MaterialTheme.colorScheme.tertiary,
            warnaTeks = MaterialTheme.colorScheme.onTertiary,
            modifier = modifier
        )
    }
}
