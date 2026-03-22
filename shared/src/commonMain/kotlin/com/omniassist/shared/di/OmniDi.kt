package com.omniassist.shared.di

import com.omniassist.shared.data.db.DatabaseDriverFactory
import com.omniassist.shared.data.repository.FinanceRepositoryImpl
import com.omniassist.shared.data.repository.HealthRepositoryImpl
import com.omniassist.shared.data.repository.NotesRepositoryImpl
import com.omniassist.shared.data.repository.TaskRepositoryImpl
import com.omniassist.shared.data.repository.TravelRepositoryImpl
import com.omniassist.shared.db.OmniAssistDb
import com.omniassist.shared.domain.repository.FinanceRepository
import com.omniassist.shared.domain.repository.HealthRepository
import com.omniassist.shared.domain.repository.NotesRepository
import com.omniassist.shared.domain.repository.TaskRepository
import com.omniassist.shared.domain.repository.TravelRepository
import com.omniassist.shared.domain.usecase.AddHealthEntryUseCase
import com.omniassist.shared.domain.usecase.DeleteHealthEntryUseCase
import com.omniassist.shared.domain.usecase.DeleteNoteUseCase
import com.omniassist.shared.domain.usecase.DeleteTaskUseCase
import com.omniassist.shared.domain.usecase.DeleteTransactionUseCase
import com.omniassist.shared.domain.usecase.DeleteTripUseCase
import com.omniassist.shared.domain.usecase.ObserveHealthEntriesUseCase
import com.omniassist.shared.domain.usecase.ObserveNotesUseCase
import com.omniassist.shared.domain.usecase.ObserveTasksUseCase
import com.omniassist.shared.domain.usecase.ObserveTransactionsUseCase
import com.omniassist.shared.domain.usecase.ObserveTripsUseCase
import com.omniassist.shared.domain.usecase.SearchNotesUseCase
import com.omniassist.shared.domain.usecase.UpsertNoteUseCase
import com.omniassist.shared.domain.usecase.UpsertTaskUseCase
import com.omniassist.shared.domain.usecase.UpsertTransactionUseCase
import com.omniassist.shared.domain.usecase.UpsertTripUseCase
import com.omniassist.shared.presentation.viewmodel.DashboardViewModel
import com.omniassist.shared.presentation.viewmodel.FinanceViewModel
import com.omniassist.shared.presentation.viewmodel.HealthViewModel
import com.omniassist.shared.presentation.viewmodel.NotesViewModel
import com.omniassist.shared.presentation.viewmodel.TasksViewModel
import com.omniassist.shared.presentation.viewmodel.TravelViewModel
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.dsl.module

object SharedDi {
    private var koinApp: KoinApplication? = null

    fun init(context: Any?) {
        val driverFactory = DatabaseDriverFactory(context)
        val appModule = module {
            single { driverFactory.createDriver() }
            single { OmniAssistDb(get()) }

            single<TaskRepository> { TaskRepositoryImpl(get()) }
            single<HealthRepository> { HealthRepositoryImpl(get()) }
            single<FinanceRepository> { FinanceRepositoryImpl(get()) }
            single<TravelRepository> { TravelRepositoryImpl(get()) }
            single<NotesRepository> { NotesRepositoryImpl(get()) }

            factory { ObserveTasksUseCase(get()) }
            factory { UpsertTaskUseCase(get()) }
            factory { DeleteTaskUseCase(get()) }

            factory { ObserveHealthEntriesUseCase(get()) }
            factory { AddHealthEntryUseCase(get()) }
            factory { DeleteHealthEntryUseCase(get()) }

            factory { ObserveTransactionsUseCase(get()) }
            factory { UpsertTransactionUseCase(get()) }
            factory { DeleteTransactionUseCase(get()) }

            factory { ObserveTripsUseCase(get()) }
            factory { UpsertTripUseCase(get()) }
            factory { DeleteTripUseCase(get()) }

            factory { ObserveNotesUseCase(get()) }
            factory { SearchNotesUseCase(get()) }
            factory { UpsertNoteUseCase(get()) }
            factory { DeleteNoteUseCase(get()) }

            factory { DashboardViewModel(get(), get(), get(), get()) }
            factory { TasksViewModel(get(), get(), get()) }
            factory { HealthViewModel(get(), get(), get()) }
            factory { FinanceViewModel(get(), get(), get()) }
            factory { TravelViewModel(get(), get(), get()) }
            factory { NotesViewModel(get(), get(), get(), get()) }
        }

        koinApp = startKoin {
            modules(appModule)
        }
    }

    private fun requireKoin(): org.koin.core.Koin {
        return checkNotNull(koinApp) { "SharedDi not initialized" }.koin
    }

    fun dashboardViewModel(): DashboardViewModel = requireKoin().get()
    fun tasksViewModel(): TasksViewModel = requireKoin().get()
    fun healthViewModel(): HealthViewModel = requireKoin().get()
    fun financeViewModel(): FinanceViewModel = requireKoin().get()
    fun travelViewModel(): TravelViewModel = requireKoin().get()
    fun notesViewModel(): NotesViewModel = requireKoin().get()
}
