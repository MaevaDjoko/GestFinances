package com.mesfinances.ui.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mesfinances.data.CategorieEntity
import com.mesfinances.data.CategorieUtilisation
import com.mesfinances.data.FinancesRepository
import com.mesfinances.resources.Res
import com.mesfinances.resources.categories_suppression_impossible
import com.mesfinances.resources.categories_supprimee
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CategoriesViewModel(private val repo: FinancesRepository) : ViewModel() {
    val categories: StateFlow<List<CategorieUtilisation>> =
        repo.categoriesAvecUtilisation.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _messages = Channel<MessageCategorie>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    fun enregistrer(c: CategorieEntity) {
        viewModelScope.launch { repo.enregistrerCategorie(c) }
    }

    fun supprimer(c: CategorieUtilisation) {
        viewModelScope.launch {
            if (repo.supprimerCategorie(c.id)) _messages.send(MessageCategorie(Res.string.categories_supprimee, c.nom))
            else _messages.send(MessageCategorie(Res.string.categories_suppression_impossible, c.nom))
        }
    }
}
