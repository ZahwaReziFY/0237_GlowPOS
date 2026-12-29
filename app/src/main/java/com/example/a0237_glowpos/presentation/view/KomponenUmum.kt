package com.example.a0237_glowpos.presentation.view

import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.togetherWith
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.AnimatedContent
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.a0237_glowpos.presentation.viewmodel.PESAN_GAGAL_TERHUBUNG
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay

// ===================== LOGO GLOWPOS =====================
// Logo monogram G dan nama aplikasi, dipakai di Login dan Register
@Composable
fun LogoGlowPOS(
    modifier: Modifier = Modifier,
    ukuranLogo: Dp = 40.dp
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Image(
            painter = painterResource(R.drawable.logo_glowpos),
            contentDescription = null,
            modifier = Modifier.size(ukuranLogo)
        )
        Spacer(Modifier.width(dimensionResource(R.dimen.padding_small)))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

// ===================== TOP BAR DENGAN TOMBOL KEMBALI =====================
// Halaman selain menu utama punya judul dan tombol kembali (SRS 4.1).
// Bentuk mengikuti prototype Figma: tombol bulat putih dan judul tebal
@Composable
fun TopBarKembali(
    judul: String,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sumber = remember { MutableInteractionSource() }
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
            modifier = Modifier
                .efekTekan(sumber)
                .size(40.dp)
        ) {
            IconButton(onClick = navigateUp, interactionSource = sumber) {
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
    val pengaturFokus = LocalFocusManager.current
    // Tinggi kolom berubah halus saat pesan error muncul atau hilang
    Column(modifier = modifier.fillMaxWidth().animateContentSize(tweenKeluar(DURASI_SINGKAT))) {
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
            // Tombol Done/Selesai menutup keyboard
            keyboardActions = KeyboardActions(onDone = {
                pengaturFokus.clearFocus()
                onDone()
            }),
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
    sedangMemuat: Boolean = false,
    // Ikon opsional di kiri teks, misalnya ikon Kasir di Beranda
    ikon: ImageVector? = null,
    // Warna latar, merah untuk aksi yang menghapus data
    warnaLatar: Color = MaterialTheme.colorScheme.primary
) {
    val sumber = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = enabled && !sedangMemuat,
        colors = ButtonDefaults.buttonColors(containerColor = warnaLatar),
        shape = CircleShape,
        interactionSource = sumber,
        modifier = modifier
            .efekTekan(sumber)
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
            if (ikon != null) {
                Icon(imageVector = ikon, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(dimensionResource(R.dimen.padding_small)))
            }
            Text(text = teks, style = MaterialTheme.typography.titleMedium)
        }
    }
}

// ===================== TOMBOL KAPSUL BERWARNA =====================
// Tombol kapsul dengan warna tertentu, contoh "Hapus" merah atau "Batal" abu,
// dengan efek ditekan yang sama dengan TombolUtama
@Composable
fun TombolKapsul(
    teks: String,
    onClick: () -> Unit,
    warnaLatar: Color,
    warnaTeks: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val sumber = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        interactionSource = sumber,
        colors = ButtonDefaults.buttonColors(containerColor = warnaLatar, contentColor = warnaTeks),
        modifier = modifier
            .efekTekan(sumber)
            .height(dimensionResource(R.dimen.tinggi_tombol))
    ) {
        Text(text = teks, style = MaterialTheme.typography.titleMedium)
    }
}

// ===================== SNACKBAR PESAN =====================
// Pesan berhasil dan error umum ditampilkan dengan snackbar (SRS 4.1).
// Jika server tidak bisa dihubungi, snackbar diberi tombol "Coba Lagi" (UMUM-04)
suspend fun SnackbarHostState.tampilkanPesan(
    pesan: String,
    labelCobaLagi: String,
    onCobaLagi: (() -> Unit)? = null
) {
    val bisaCobaLagi = pesan == PESAN_GAGAL_TERHUBUNG && onCobaLagi != null
    val hasil = showSnackbar(
        message = pesan,
        actionLabel = if (bisaCobaLagi) labelCobaLagi else null,
        duration = if (bisaCobaLagi) SnackbarDuration.Long else SnackbarDuration.Short
    )
    if (hasil == SnackbarResult.ActionPerformed) onCobaLagi?.invoke()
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
        IkonStatus(ikon = Icons.Outlined.CloudOff)
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
        Text(
            text = pesan,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        // Petunjuk singkat jika server tidak bisa dihubungi
        if (pesan == PESAN_GAGAL_TERHUBUNG) {
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_extra_small)))
            Text(
                text = stringResource(R.string.petunjuk_server),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_large)))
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
    sedangMemuat: Boolean = false,
    // true untuk aksi yang menghapus atau membatalkan data: ikon peringatan dan tombol "Ya" merah
    berbahaya: Boolean = true
) {
    val getar = LocalHapticFeedback.current
    Dialog(onDismissRequest = { if (!sedangMemuat) onBatal() }) {
        Surface(
            shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_besar)),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.munculDialog()
        ) {
            Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))) {
                if (berbahaya) {
                    IkonStatus(
                        ikon = Icons.Outlined.ErrorOutline,
                        warnaLatar = MaterialTheme.colorScheme.errorContainer,
                        warnaIkon = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
                }
                Text(
                    text = pesan,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                    TombolKapsul(
                        teks = stringResource(R.string.batal),
                        onClick = onBatal,
                        enabled = !sedangMemuat,
                        warnaLatar = MaterialTheme.colorScheme.surfaceVariant,
                        warnaTeks = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    TombolUtama(
                        teks = stringResource(R.string.ya),
                        // Getaran ringan sebagai tanda aksi diterima
                        onClick = {
                            getar.performHapticFeedback(HapticFeedbackType.ContextClick)
                            onYa()
                        },
                        warnaLatar = if (berbahaya) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        sedangMemuat = sedangMemuat,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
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
        IkonStatus(ikon = Icons.Outlined.Inventory2)
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

// Ikon dalam lingkaran Blush untuk tampilan kosong dan gagal
@Composable
fun IkonStatus(
    ikon: ImageVector,
    modifier: Modifier = Modifier,
    warnaLatar: Color = MaterialTheme.colorScheme.secondaryContainer,
    warnaIkon: Color = MaterialTheme.colorScheme.onSecondaryContainer
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(64.dp)
            .background(warnaLatar, CircleShape)
    ) {
        Icon(imageVector = ikon, contentDescription = null, tint = warnaIkon, modifier = Modifier.size(32.dp))
    }
}

// ===================== BARIS LABEL DAN NILAI =====================
// Label di kiri, nilai tebal di kanan (prototype Figma). Dipakai di Detail Produk,
// Detail Nota, Detail Laporan, dan Profil
@Composable
fun BarisLabelNilai(label: String, nilai: String, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.padding_small))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(dimensionResource(R.dimen.padding_medium)))
        Text(
            text = nilai,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// Garis tipis di antara baris
@Composable
fun GarisPemisah(modifier: Modifier = Modifier) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = modifier)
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

// Stok kurang dari atau sama dengan 5 dianggap menipis (PRD-04, DSB-02)
const val BATAS_STOK_MENIPIS = 5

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
        stok <= BATAS_STOK_MENIPIS -> BadgeLabel(
            teks = stringResource(R.string.label_stok_menipis),
            warnaLatar = MaterialTheme.colorScheme.tertiary,
            warnaTeks = MaterialTheme.colorScheme.onTertiary,
            modifier = modifier
        )
    }
}

// ===================== ANGKA BERANIMASI =====================
// Angka seperti total, jumlah, subtotal, kembalian, dan omzet berganti dengan
// geser halus: dari bawah saat nilainya bertambah, dari atas saat berkurang
@Composable
fun TeksAngka(
    teks: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    nilai: Long = 0L,
    color: Color = Color.Unspecified
) {
    AnimatedContent(
        targetState = nilai to teks,
        transitionSpec = {
            val naik = targetState.first >= initialState.first
            val masuk = slideInVertically(tweenKeluar(DURASI_SINGKAT)) { tinggi -> if (naik) tinggi / 2 else -tinggi / 2 } +
                fadeIn(tweenKeluar(DURASI_SINGKAT))
            val keluar = slideOutVertically(tweenKeluar(DURASI_SINGKAT)) { tinggi -> if (naik) -tinggi / 2 else tinggi / 2 } +
                fadeOut(tweenKeluar(DURASI_SINGKAT))
            (masuk togetherWith keluar).using(SizeTransform(clip = false))
        },
        label = "teks_angka",
        modifier = modifier
    ) { (_, teksTampil) ->
        Text(text = teksTampil, style = style, color = color)
    }
}

// ===================== PEMISAH RIBUAN =====================
// Angka uang tampil dengan titik ribuan saat diketik, contoh 100000 -> 100.000.
// Nilai yang disimpan tetap angka tanpa titik
object PemisahRibuan : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val asli = text.text
        if (asli.isEmpty() || !asli.all { it.isDigit() }) {
            return TransformedText(text, OffsetMapping.Identity)
        }
        val hasil = StringBuilder()
        val keTampil = IntArray(asli.length + 1)
        val keAsli = mutableListOf<Int>()
        asli.forEachIndexed { indeks, angka ->
            if (indeks > 0 && (asli.length - indeks) % 3 == 0) {
                hasil.append('.')
                keAsli.add(indeks)
            }
            keTampil[indeks] = hasil.length
            keAsli.add(indeks)
            hasil.append(angka)
        }
        keTampil[asli.length] = hasil.length
        keAsli.add(asli.length)

        val pemetaan = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int = keTampil[offset.coerceIn(0, asli.length)]
            override fun transformedToOriginal(offset: Int): Int = keAsli[offset.coerceIn(0, hasil.length)]
        }
        return TransformedText(AnnotatedString(hasil.toString()), pemetaan)
    }
}

// ===================== ATURAN MOTION GLOWPOS =====================
// 1. Easing ease-out, tidak ada animasi linear
// 2. Stagger 50 ms per item daftar
// 3. Ditekan: skala 0.96, lalu kembali dengan spring
// 4. Durasi 200–300 ms
// 5. Dropdown muncul dari kolom yang diketuk (bawaan DropdownMenu Material 3)

const val DURASI_SINGKAT = 200
const val DURASI_NORMAL = 250
const val DURASI_PANJANG = 300
const val JEDA_STAGGER = 50

// Hanya 10 item pertama yang muncul bergantian, supaya daftar panjang tidak lama
private const val BATAS_STAGGER = 10

val EasingKeluar: Easing = EaseOutCubic

// Tween dengan easing ease-out
fun <T> tweenKeluar(durasi: Int = DURASI_NORMAL, jeda: Int = 0): TweenSpec<T> =
    tween(durationMillis = durasi, delayMillis = jeda, easing = EasingKeluar)

// Efek ditekan: mengecil ke 0.96 saat ditekan, lalu kembali dengan spring.
// interactionSource harus sama dengan yang dipakai tombol atau kartu
fun Modifier.efekTekan(interactionSource: InteractionSource): Modifier = composed {
    val ditekan by interactionSource.collectIsPressedAsState()
    val skala by animateFloatAsState(
        targetValue = if (ditekan) 0.96f else 1f,
        animationSpec = if (ditekan) {
            tweenKeluar<Float>(durasi = 100)
        } else {
            spring<Float>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        },
        label = "skala_tekan"
    )
    graphicsLayer {
        scaleX = skala
        scaleY = skala
    }
}

// Menyimpan item yang sudah dianimasikan, supaya tidak diputar ulang saat di-scroll
@Composable
fun rememberPenandaMuncul(): MutableSet<Any> = remember { mutableSetOf() }

// Item daftar muncul bergantian: memudar masuk dan naik sedikit,
// dengan jeda 50 ms per item dan durasi 300 ms ease-out
fun Modifier.munculBertahap(indeks: Int, kunci: Any, penanda: MutableSet<Any>): Modifier = composed {
    val perluAnimasi = remember(kunci) { kunci !in penanda && indeks < BATAS_STAGGER }
    val progres = remember(kunci) { Animatable(if (perluAnimasi) 0f else 1f) }

    LaunchedEffect(kunci) {
        penanda.add(kunci)
        if (perluAnimasi) {
            delay(indeks * JEDA_STAGGER.toLong())
            progres.animateTo(1f, tweenKeluar(DURASI_PANJANG))
        }
    }

    graphicsLayer {
        alpha = progres.value
        translationY = (1f - progres.value) * 16.dp.toPx()
    }
}

// Dialog muncul dengan skala 0.92 -> 1 dan memudar masuk, 250 ms ease-out
fun Modifier.munculDialog(): Modifier = composed {
    val progres = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progres.animateTo(1f, tweenKeluar(DURASI_NORMAL))
    }
    graphicsLayer {
        val skala = 0.92f + 0.08f * progres.value
        scaleX = skala
        scaleY = skala
        alpha = progres.value
    }
}
