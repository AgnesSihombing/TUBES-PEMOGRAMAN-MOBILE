package com.sigap.mobile.navigation

import android.widget.Toast
import android.net.Uri
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import com.sigap.mobile.data.Preferensi
import com.sigap.mobile.data.masukDenganGoogle
import com.sigap.mobile.data.pesanErrorGoogle
import kotlinx.coroutines.launch

import com.kampus.sigap.navigation.Routes as UserRoutes
import com.kampus.sigap.ui.components.BottomTab
import com.kampus.sigap.ui.screens.auth.EmailVerificationScreen
import com.kampus.sigap.ui.screens.auth.ForgotPasswordScreen
import com.kampus.sigap.ui.screens.auth.LoginScreen
import com.kampus.sigap.ui.screens.auth.RegisterScreen
import com.kampus.sigap.ui.screens.home.HomeScreen
import com.kampus.sigap.ui.screens.notification.NotificationScreen
import com.kampus.sigap.ui.screens.onboarding.OnboardingScreen
import com.kampus.sigap.ui.screens.profile.AboutScreen
import com.kampus.sigap.ui.screens.profile.ChangePasswordScreen
import com.kampus.sigap.ui.screens.profile.ChangeEmailScreen
import com.kampus.sigap.ui.screens.profile.MySuggestionsScreen
import com.kampus.sigap.ui.screens.profile.SuggestionScreen
import com.kampus.sigap.ui.screens.profile.SuggestionSentScreen
import com.kampus.sigap.ui.screens.profile.FaqScreen
import com.kampus.sigap.ui.screens.profile.PrivacyScreen
import com.kampus.sigap.ui.screens.profile.ProfileScreen
import com.kampus.sigap.ui.screens.profile.TermsScreen
import com.kampus.sigap.ui.screens.report.CreateReportScreen
import com.kampus.sigap.ui.screens.report.EditReportScreen
import com.kampus.sigap.ui.screens.report.FeedbackScreen
import com.kampus.sigap.ui.screens.report.MyReportsScreen
import com.kampus.sigap.ui.screens.report.ReportDetailScreen
import com.kampus.sigap.ui.screens.report.ReportSuccessScreen
import com.kampus.sigap.ui.screens.splash.SplashScreen

import com.google.firebase.firestore.FirebaseFirestore
import com.sigap.mobile.data.model.LaporanStatus
import com.sigap.mobile.ui.admin.AdminTab
import com.sigap.mobile.ui.admin.announcement.AnnouncementFormScreen
import com.sigap.mobile.ui.admin.announcement.AnnouncementListScreen
import com.sigap.mobile.ui.admin.dashboard.DashboardScreen
import com.sigap.mobile.ui.admin.faq.FaqFormScreen
import com.sigap.mobile.ui.admin.faq.ManageFaqScreen
import com.sigap.mobile.ui.admin.building.FacultyListScreen
import com.sigap.mobile.ui.admin.building.BuildingListScreen
import com.sigap.mobile.ui.admin.building.RoomListScreen
import com.sigap.mobile.ui.admin.building.FacultyFormScreen
import com.sigap.mobile.ui.admin.building.BuildingFormScreen
import com.sigap.mobile.ui.admin.building.RoomFormScreen
import com.sigap.mobile.ui.admin.manage.ManageScreen
import com.sigap.mobile.ui.admin.report.AdminReportListScreen
import com.sigap.mobile.ui.admin.report.AdminReportDetailScreen
import com.sigap.mobile.ui.admin.report.AdminFeedbackScreen
import com.sigap.mobile.ui.admin.report.UpdateStatusScreen
import com.sigap.mobile.ui.admin.report.AssignVendorScreen
import com.sigap.mobile.ui.admin.suggestion.SuggestionListScreen
import com.sigap.mobile.ui.admin.suggestion.SuggestionDetailScreen
import com.sigap.mobile.ui.admin.user.UserFormScreen
import com.sigap.mobile.ui.admin.user.ManageUsersScreen
import com.sigap.mobile.ui.admin.vendor.VendorFormScreen
import com.sigap.mobile.ui.admin.vendor.ManageVendorScreen

object Routes {
    const val DASHBOARD = "admin/beranda"
    const val LAPORAN = "admin/laporan?filter={filter}"
    const val DETAIL = "admin/laporan/{id}"
    const val TUGASKAN = "admin/laporan/{id}/tugaskan"
    const val STATUS = "admin/laporan/{id}/status"
    const val FEEDBACK = "admin/laporan/{id}/feedback"
    const val KELOLA = "admin/kelola"
    const val PENGGUNA = "admin/pengguna"
    const val FORM_PENGGUNA = "admin/pengguna/{id}"
    const val VENDOR = "admin/vendor"
    const val FORM_VENDOR = "admin/vendor/{id}"
    const val FAKULTAS = "admin/fakultas"
    const val GEDUNG = "admin/fakultas/{id}"
    const val RUANGAN = "admin/gedung/{id}"
    const val FORM_FAKULTAS = "admin/form-fakultas/{id}"
    const val FORM_GEDUNG = "admin/form-gedung/{id}/{induk}"
    const val FORM_RUANGAN = "admin/form-ruangan/{id}/{induk}"
    const val MASUKAN = "admin/masukan"
    const val DETAIL_MASUKAN = "admin/masukan/{id}"
    const val FAQ = "admin/faq"
    const val FORM_FAQ = "admin/faq/{id}"
    const val PENGUMUMAN = "admin/pengumuman"
    const val FORM_PENGUMUMAN = "admin/pengumuman/baru"

    const val BARU = "baru"
    private fun e(id: String) = Uri.encode(id.ifBlank { BARU })

    fun laporan(filter: LaporanStatus? = null) = "admin/laporan?filter=${filter?.name.orEmpty()}"
    fun detail(id: String) = "admin/laporan/${e(id)}"
    fun tugaskan(id: String) = "admin/laporan/${e(id)}/tugaskan"
    fun status(id: String) = "admin/laporan/${e(id)}/status"
    fun feedback(id: String) = "admin/laporan/${e(id)}/feedback"
    fun formPengguna(id: String = "") = "admin/pengguna/${e(id)}"
    fun formVendor(id: String = "") = "admin/vendor/${e(id)}"
    fun gedung(idFakultas: String) = "admin/fakultas/${e(idFakultas)}"
    fun ruangan(idGedung: String) = "admin/gedung/${e(idGedung)}"
    fun formFakultas(id: String = "") = "admin/form-fakultas/${e(id)}"
    fun formGedung(id: String = "", idFakultas: String = "") = "admin/form-gedung/${e(id)}/${e(idFakultas)}"
    fun formRuangan(id: String = "", idGedung: String = "") = "admin/form-ruangan/${e(id)}/${e(idGedung)}"
    fun detailMasukan(id: String) = "admin/masukan/${e(id)}"
    fun formFaq(id: String = "") = "admin/faq/${e(id)}"
}

private fun androidx.navigation.NavBackStackEntry.arg(nama: String): String =
    arguments?.getString(nama).orEmpty().let { if (it == Routes.BARU) "" else it }

private val ADMIN_EMAILS = listOf("admin@sigap.com")

private fun AdminTab.route() = when (this) {
    AdminTab.Beranda -> Routes.DASHBOARD
    AdminTab.Laporan -> Routes.laporan()
    AdminTab.Kelola -> Routes.KELOLA
}

private fun NavHostController.navigateAdminTab(tab: AdminTab) {
    if (tab == AdminTab.Beranda) {
        if (!popBackStack(Routes.DASHBOARD, inclusive = false)) {
            navigate(Routes.DASHBOARD) { popUpTo(0) { inclusive = true } }
        }
        return
    }
    navigate(tab.route()) {
        popUpTo(Routes.DASHBOARD)
        launchSingleTop = true
    }
}

private fun NavHostController.navigateUserTab(route: String) {
    if (route == UserRoutes.Home) {
        if (!popBackStack(UserRoutes.Home, inclusive = false)) {
            navigate(UserRoutes.Home) { popUpTo(0) { inclusive = true } }
        }
        return
    }
    navigate(route) {
        popUpTo(UserRoutes.Home)
        launchSingleTop = true
    }
}

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController()
) {
    val onTabClick: (BottomTab) -> Unit = { navController.navigateUserTab(it.route) }
    val onAddClick: () -> Unit = {
        navController.navigate(UserRoutes.CreateReport) { launchSingleTop = true }
    }
    val idArgument = listOf(navArgument(UserRoutes.ARG_REPORT_ID) { type = NavType.StringType })

    NavHost(
        navController = navController,
        startDestination = UserRoutes.Splash,
        enterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 12 } },
        exitTransition = { fadeOut(tween(200)) },
        popEnterTransition = { fadeIn(tween(300)) },
        popExitTransition = { fadeOut(tween(200)) + slideOutHorizontally(tween(300)) { it / 12 } }
    ) {

        composable(UserRoutes.Splash) {
            SplashScreen(
                onFinished = {
                    val auth = FirebaseAuth.getInstance()
                    val user = auth.currentUser
                    fun ke(tujuan: String) = navController.navigate(tujuan) {
                        popUpTo(UserRoutes.Splash) { inclusive = true }
                    }
                    val halamanMasuk = if (Preferensi.onboardingSelesai) UserRoutes.Login else UserRoutes.Onboarding

                    when {
                        user == null -> ke(halamanMasuk)
                        !Preferensi.ingatSaya -> { auth.signOut(); ke(halamanMasuk) }
                        user.email in ADMIN_EMAILS -> ke(Routes.DASHBOARD)
                        !user.isEmailVerified -> { auth.signOut(); ke(halamanMasuk) }
                        else -> {
                            FirebaseFirestore.getInstance().collection("users").document(user.uid).get()
                                .addOnSuccessListener { dok ->
                                    if (dok.exists() && dok.getBoolean("aktif") != false) ke(UserRoutes.Home)
                                    else { auth.signOut(); ke(UserRoutes.Login) }
                                }
                                .addOnFailureListener { ke(UserRoutes.Home) }
                        }
                    }
                }
            )
        }
        composable(UserRoutes.Onboarding) {
            OnboardingScreen(
                onFinished = {
                    Preferensi.onboardingSelesai = true
                    navController.navigate(UserRoutes.Login) {
                        popUpTo(UserRoutes.Onboarding) { inclusive = true }
                    }
                }
            )
        }

        composable(UserRoutes.Login) {
            var error by remember { mutableStateOf<String?>(null) }
            var loading by remember { mutableStateOf(false) }
            val context = LocalContext.current
            val scope = rememberCoroutineScope()

            fun bukaHalamanAwal(email: String?) {
                if (email in ADMIN_EMAILS) {
                    navController.navigate(Routes.DASHBOARD) { popUpTo(UserRoutes.Login) { inclusive = true } }
                    return
                }
                val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
                loading = true
                FirebaseFirestore.getInstance().collection("users").document(uid).get()
                    .addOnSuccessListener { dok ->
                        loading = false
                        if (!dok.exists()) {
                            FirebaseAuth.getInstance().signOut()
                            error = "Akun tidak terdaftar atau sudah dihapus admin. Hubungi admin kampus."
                        } else if (dok.getBoolean("aktif") == false) {
                            FirebaseAuth.getInstance().signOut()
                            error = "Akun kamu dinonaktifkan. Hubungi admin kampus."
                        } else {
                            navController.navigate(UserRoutes.Home) { popUpTo(UserRoutes.Login) { inclusive = true } }
                        }
                    }
                    .addOnFailureListener {
                        loading = false
                        FirebaseAuth.getInstance().signOut()
                        error = "Gagal memeriksa akun. Periksa koneksi internet."
                    }
            }

            LoginScreen(
                onLogin = { email, password ->
                    loading = true
                    error = null
                    FirebaseAuth.getInstance()
                        .signInWithEmailAndPassword(email, password)
                        .addOnSuccessListener { result ->
                            loading = false
                            val user = result.user
                            val isAdmin = user?.email in ADMIN_EMAILS
                            if (user != null && !isAdmin && !user.isEmailVerified) {
                                FirebaseAuth.getInstance().setLanguageCode("id")
                                user.sendEmailVerification()
                                Toast.makeText(
                                    context,
                                    "Email belum diverifikasi. Tautan baru sudah dikirim ke ${user.email}.",
                                    Toast.LENGTH_LONG
                                ).show()
                                navController.navigate(UserRoutes.EmailVerification) {
                                    popUpTo(UserRoutes.Login) { inclusive = false }
                                }
                            } else {
                                bukaHalamanAwal(user?.email)
                            }
                        }
                        .addOnFailureListener {
                            loading = false
                            error = "Email atau kata sandi salah"
                        }
                },
                onForgotPassword = { navController.navigate(UserRoutes.ForgotPassword) },
                onRegister = { navController.navigate(UserRoutes.Register) },
                onGoogle = {
                    loading = true
                    error = null
                    scope.launch {
                        masukDenganGoogle(context, harusSudahTerdaftar = true)
                            .onSuccess { user ->
                                loading = false
                                bukaHalamanAwal(user.email)
                            }
                            .onFailure {
                                loading = false
                                error = pesanErrorGoogle(it)
                            }
                    }
                },
                isLoading = loading,
                errorMessage = error
            )
        }
        composable(UserRoutes.Register) {
            RegisterScreen(
                onBack = { navController.popBackStack() },
                onRegistered = {
                    navController.navigate(UserRoutes.EmailVerification) {
                        popUpTo(UserRoutes.Register) { inclusive = true }
                    }
                },
                onGoogleSignedIn = {
                    navController.navigate(UserRoutes.Home) {
                        popUpTo(UserRoutes.Login) { inclusive = true }
                    }
                }
            )
        }
        composable(UserRoutes.EmailVerification) {
            val keLogin: () -> Unit = {
                FirebaseAuth.getInstance().signOut()
                navController.navigate(UserRoutes.Login) {
                    popUpTo(UserRoutes.Login) { inclusive = true }
                }
            }
            EmailVerificationScreen(
                onBack = keLogin,
                onFinished = keLogin
            )
        }
        composable(UserRoutes.ForgotPassword) {
            ForgotPasswordScreen(
                onBack = { navController.popBackStack() },
                onKembaliKeMasuk = {
                    if (!navController.popBackStack(UserRoutes.Login, inclusive = false)) {
                        navController.navigate(UserRoutes.Login) { popUpTo(0) { inclusive = true } }
                    }
                }
            )
        }
        composable(UserRoutes.ChangeEmail) {
            ChangeEmailScreen(
                onBack = { navController.popBackStack() },
                onTabClick = onTabClick,
                onAddClick = onAddClick
            )
        }
        composable(UserRoutes.ChangePassword) {
            ChangePasswordScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
                onTabClick = onTabClick,
                onAddClick = onAddClick
            )
        }

        composable(UserRoutes.Home) {
            HomeScreen(
                onTabClick = onTabClick,
                onAddClick = onAddClick,
                onReportClick = { navController.navigate(UserRoutes.reportDetail(it)) }
            )
        }
        composable(UserRoutes.MyReports) {
            MyReportsScreen(
                onBack = { navController.popBackStack() },
                onReportClick = { navController.navigate(UserRoutes.reportDetail(it)) },
                onTabClick = onTabClick,
                onAddClick = onAddClick
            )
        }
        composable(UserRoutes.ReportDetail, arguments = idArgument) { entry ->
            val id = entry.arguments?.getString(UserRoutes.ARG_REPORT_ID).orEmpty()
            ReportDetailScreen(
                reportId = id,
                onBack = { navController.popBackStack() },
                onTabClick = onTabClick,
                onAddClick = onAddClick,
                onEdit = { navController.navigate(UserRoutes.editReport(id)) },
                onFeedback = { navController.navigate(UserRoutes.feedback(id)) },
                onKembaliKeLaporan = {
                    navController.navigate(UserRoutes.MyReports) {
                        popUpTo(UserRoutes.Home)
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(UserRoutes.EditReport, arguments = idArgument) { entry ->
            val id = entry.arguments?.getString(UserRoutes.ARG_REPORT_ID).orEmpty()
            EditReportScreen(
                reportId = id,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
        composable(UserRoutes.Feedback, arguments = idArgument) { entry ->
            val id = entry.arguments?.getString(UserRoutes.ARG_REPORT_ID).orEmpty()
            FeedbackScreen(
                reportId = id,
                onBack = { navController.popBackStack() },
                onSubmitted = { navController.popBackStack() }
            )
        }
        composable(UserRoutes.CreateReport) {
            CreateReportScreen(
                onBack = { navController.popBackStack() },
                onSubmitted = { number ->
                    navController.navigate(UserRoutes.reportSuccess(number)) {
                        popUpTo(UserRoutes.CreateReport) { inclusive = true }
                    }
                }
            )
        }
        composable(
            UserRoutes.ReportSuccess,
            arguments = listOf(navArgument(UserRoutes.ARG_REPORT_NUMBER) { type = NavType.StringType })
        ) { entry ->
            val number = entry.arguments?.getString(UserRoutes.ARG_REPORT_NUMBER).orEmpty()
            ReportSuccessScreen(
                reportNumber = number,
                onViewReports = {
                    navController.navigate(UserRoutes.MyReports) { popUpTo(UserRoutes.Home) }
                },
                onBackHome = { navController.popBackStack(UserRoutes.Home, inclusive = false) }
            )
        }
        composable(UserRoutes.Notifications) {
            NotificationScreen(
                onBack = { navController.popBackStack() },
                onReportClick = { navController.navigate(UserRoutes.reportDetail(it)) },
                onTabClick = onTabClick,
                onAddClick = onAddClick
            )
        }
        composable(UserRoutes.Profile) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onChangePassword = { navController.navigate(UserRoutes.ChangePassword) },
                onFaq = { navController.navigate(UserRoutes.Faq) },
                onAbout = { navController.navigate(UserRoutes.About) },
                onLogout = {
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate(UserRoutes.Login) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onTabClick = onTabClick,
                onAddClick = onAddClick,
                onSuggestion = { navController.navigate(UserRoutes.Suggestion) },
                onChangeEmail = { navController.navigate(UserRoutes.ChangeEmail) }
            )
        }
        composable(UserRoutes.Suggestion) {
            SuggestionScreen(
                onBack = { navController.popBackStack() },
                onTerkirim = {
                    navController.navigate(UserRoutes.SuggestionSent) {
                        popUpTo(UserRoutes.Suggestion) { inclusive = true }
                    }
                },
                onTabClick = onTabClick,
                onAddClick = onAddClick,
                onMasukanSaya = { navController.navigate(UserRoutes.MySuggestions) }
            )
        }
        composable(UserRoutes.MySuggestions) {
            MySuggestionsScreen(
                onBack = { navController.popBackStack() },
                onTabClick = onTabClick,
                onAddClick = onAddClick
            )
        }
        composable(UserRoutes.SuggestionSent) {
            SuggestionSentScreen(
                onKembaliKeBeranda = { navController.popBackStack(UserRoutes.Home, inclusive = false) }
            )
        }
        composable(UserRoutes.Faq) { FaqScreen(onBack = { navController.popBackStack() }) }
        composable(UserRoutes.About) {
            AboutScreen(
                onBack = { navController.popBackStack() },
                onTerms = { navController.navigate(UserRoutes.Terms) },
                onPrivacy = { navController.navigate(UserRoutes.Privacy) }
            )
        }
        composable(UserRoutes.Terms) { TermsScreen(onBack = { navController.popBackStack() }) }
        composable(UserRoutes.Privacy) { PrivacyScreen(onBack = { navController.popBackStack() }) }

        val keTab: (AdminTab) -> Unit = { navController.navigateAdminTab(it) }
        val idArg = listOf(navArgument("id") { type = NavType.StringType })
        val idIndukArg = listOf(
            navArgument("id") { type = NavType.StringType },
            navArgument("induk") { type = NavType.StringType }
        )

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                onTabSelected = keTab,
                onLaporanClick = { navController.navigate(Routes.detail(it)) },
                onLihatSemuaMenunggu = { navController.navigate(Routes.laporan(LaporanStatus.MenungguVerifikasi)) },
                onKeluar = {
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate(UserRoutes.Login) { popUpTo(0) { inclusive = true } }
                }
            )
        }

        composable(
            Routes.LAPORAN,
            arguments = listOf(navArgument("filter") { type = NavType.StringType; defaultValue = "" })
        ) { entry ->
            val filter = entry.arguments?.getString("filter").orEmpty()
            AdminReportListScreen(
                filterAwal = LaporanStatus.entries.firstOrNull { it.name == filter },
                onTabSelected = keTab,
                onLaporanClick = { navController.navigate(Routes.detail(it)) }
            )
        }
        composable(Routes.DETAIL, arguments = idArg) { entry ->
            val id = entry.arg("id")
            AdminReportDetailScreen(
                id = id,
                onBack = { navController.popBackStack() },
                onTabSelected = keTab,
                onTugaskanVendor = { navController.navigate(Routes.tugaskan(id)) },
                onPerbaruiStatus = { navController.navigate(Routes.status(id)) },
                onLihatFeedback = { navController.navigate(Routes.feedback(id)) }
            )
        }
        composable(Routes.TUGASKAN, arguments = idArg) { entry ->
            AssignVendorScreen(
                id = entry.arg("id"),
                onBack = { navController.popBackStack() },
                onTabSelected = keTab,
                onSelesai = { navController.popBackStack() },
                onTambahVendor = { navController.navigate(Routes.formVendor()) }
            )
        }
        composable(Routes.STATUS, arguments = idArg) { entry ->
            UpdateStatusScreen(
                id = entry.arg("id"),
                onBack = { navController.popBackStack() },
                onTabSelected = keTab,
                onSelesai = { navController.popBackStack() }
            )
        }
        composable(Routes.FEEDBACK, arguments = idArg) { entry ->
            AdminFeedbackScreen(id = entry.arg("id"), onBack = { navController.popBackStack() })
        }

        composable(Routes.KELOLA) {
            ManageScreen(
                onTabSelected = keTab,
                onPengguna = { navController.navigate(Routes.PENGGUNA) },
                onVendor = { navController.navigate(Routes.VENDOR) },
                onGedung = { navController.navigate(Routes.FAKULTAS) },
                onSuggestion = { navController.navigate(Routes.MASUKAN) },
                onFaq = { navController.navigate(Routes.FAQ) },
                onPengumuman = { navController.navigate(Routes.PENGUMUMAN) }
            )
        }

        composable(Routes.PENGGUNA) {
            ManageUsersScreen(
                onBack = { navController.popBackStack() },
                onTabSelected = keTab,
                onTambah = { navController.navigate(Routes.formPengguna()) },
                onPenggunaClick = { navController.navigate(Routes.formPengguna(it)) }
            )
        }
        composable(Routes.FORM_PENGGUNA, arguments = idArg) { entry ->
            UserFormScreen(
                uid = entry.arg("id"),
                onBack = { navController.popBackStack() },
                onTabSelected = keTab,
                onSelesai = { navController.popBackStack() }
            )
        }

        composable(Routes.VENDOR) {
            ManageVendorScreen(
                onBack = { navController.popBackStack() },
                onTabSelected = keTab,
                onTambah = { navController.navigate(Routes.formVendor()) },
                onVendorClick = { navController.navigate(Routes.formVendor(it)) }
            )
        }
        composable(Routes.FORM_VENDOR, arguments = idArg) { entry ->
            VendorFormScreen(id = entry.arg("id"), onBack = { navController.popBackStack() }, onTabSelected = keTab)
        }

        composable(Routes.FAKULTAS) {
            FacultyListScreen(
                onBack = { navController.popBackStack() },
                onBuka = { navController.navigate(Routes.gedung(it)) },
                onTambah = { navController.navigate(Routes.formFakultas()) },
                onUbah = { navController.navigate(Routes.formFakultas(it)) }
            )
        }
        composable(Routes.GEDUNG, arguments = idArg) { entry ->
            val idFakultas = entry.arg("id")
            BuildingListScreen(
                idFakultas = idFakultas,
                onBack = { navController.popBackStack() },
                onBuka = { navController.navigate(Routes.ruangan(it)) },
                onTambah = { navController.navigate(Routes.formGedung(idFakultas = idFakultas)) },
                onUbah = { navController.navigate(Routes.formGedung(id = it)) }
            )
        }
        composable(Routes.RUANGAN, arguments = idArg) { entry ->
            val idGedung = entry.arg("id")
            RoomListScreen(
                idGedung = idGedung,
                onBack = { navController.popBackStack() },
                onTambah = { navController.navigate(Routes.formRuangan(idGedung = idGedung)) },
                onUbah = { navController.navigate(Routes.formRuangan(id = it)) }
            )
        }
        composable(Routes.FORM_FAKULTAS, arguments = idArg) { entry ->
            FacultyFormScreen(
                id = entry.arg("id"),
                onBack = { navController.popBackStack() },
                onLanjut = { idBaru ->
                    navController.navigate(Routes.formGedung(idFakultas = idBaru)) {
                        popUpTo(Routes.FORM_FAKULTAS) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.FORM_GEDUNG, arguments = idIndukArg) { entry ->
            BuildingFormScreen(
                id = entry.arg("id"),
                idFakultasAwal = entry.arg("induk"),
                onBack = { navController.popBackStack() },
                onLanjut = { idBaru ->
                    navController.navigate(Routes.formRuangan(idGedung = idBaru)) {
                        popUpTo(Routes.FORM_GEDUNG) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.FORM_RUANGAN, arguments = idIndukArg) { entry ->
            RoomFormScreen(id = entry.arg("id"), idGedungAwal = entry.arg("induk"), onBack = { navController.popBackStack() })
        }

        composable(Routes.MASUKAN) {
            SuggestionListScreen(
                onBack = { navController.popBackStack() },
                onTabSelected = keTab,
                onMasukanClick = { navController.navigate(Routes.detailMasukan(it)) }
            )
        }
        composable(Routes.DETAIL_MASUKAN, arguments = idArg) { entry ->
            SuggestionDetailScreen(id = entry.arg("id"), onBack = { navController.popBackStack() })
        }

        composable(Routes.FAQ) {
            ManageFaqScreen(
                onBack = { navController.popBackStack() },
                onTambah = { navController.navigate(Routes.formFaq()) },
                onKelola = { navController.navigate(Routes.formFaq(it)) }
            )
        }
        composable(Routes.FORM_FAQ, arguments = idArg) { entry ->
            FaqFormScreen(id = entry.arg("id"), onBack = { navController.popBackStack() })
        }

        composable(Routes.PENGUMUMAN) {
            AnnouncementListScreen(
                onBack = { navController.popBackStack() },
                onTabSelected = keTab,
                onTambah = { navController.navigate(Routes.FORM_PENGUMUMAN) }
            )
        }
        composable(Routes.FORM_PENGUMUMAN) {
            AnnouncementFormScreen(onBack = { navController.popBackStack() }, onTabSelected = keTab)
        }
    }

}