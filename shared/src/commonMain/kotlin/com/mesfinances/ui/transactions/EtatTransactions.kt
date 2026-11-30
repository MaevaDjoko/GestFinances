package com.mesfinances.ui.transactions

import com.mesfinances.data.TransactionDetaillee
import com.mesfinances.domain.Devise
import com.mesfinances.domain.Mois

data class GroupeJour(val jour: Long, val solde: Long, val operations: List<TransactionDetaillee>)

data class EtatTransactions(
    val mois: Mois = Mois.courant(),
    val devise: Devise = Devise.EUR,
    val filtre: Filtre = Filtre.TOUT,
    val groupes: List<GroupeJour> = emptyList(),
)
