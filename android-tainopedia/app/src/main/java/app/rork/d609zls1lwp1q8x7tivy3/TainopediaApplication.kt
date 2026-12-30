package app.rork.d609zls1lwp1q8x7tivy3

import app.rork.d609zls1lwp1q8x7tivy3.guidance.GuidanceKey
import android.app.Application
import app.rork.d609zls1lwp1q8x7tivy3.data.BookmarkRepository
import app.rork.d609zls1lwp1q8x7tivy3.data.ContentRepository
import app.rork.d609zls1lwp1q8x7tivy3.data.LocalBookmarkRepository
import app.rork.d609zls1lwp1q8x7tivy3.data.SampleContentRepository
import app.rork.d609zls1lwp1q8x7tivy3.data.SubmissionService
import app.rork.d609zls1lwp1q8x7tivy3.ui.AppViewModel
import app.rork.d609zls1lwp1q8x7tivy3.ui.CommunityViewModel
import app.rork.d609zls1lwp1q8x7tivy3.ui.SubmissionViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Swap the sample repository here when the shared backend is ready. */
private val appModule = module {
    single<ContentRepository> { SampleContentRepository() }
    single<BookmarkRepository> { LocalBookmarkRepository(androidContext()) }
    viewModel { AppViewModel(get(), get()) }
    single { SubmissionService() }
    viewModel { CommunityViewModel() }
    viewModel { SubmissionViewModel(get(), get()) }
}

class TainopediaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        GuidanceKey.install()
        startKoin { androidContext(this@TainopediaApplication); modules(appModule) }
    }
}
