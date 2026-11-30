package com.example.proyectorinconsur.viewmodel

import com.example.proyectorinconsur.data.repository.UsuarioRepository
import com.example.proyectorinconsur.data.session.SessionManager
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain



@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest : StringSpec({


    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    "si no hay usuarios, el login permite crear cuenta" {

        val repo = mockk<UsuarioRepository>()
        coEvery { repo.hayUsuarios() } returns false

        val vm = LoginViewModel(repo, mockk<SessionManager>())


        vm.estado.value.puedeCrearCuenta shouldBe true
    }
})