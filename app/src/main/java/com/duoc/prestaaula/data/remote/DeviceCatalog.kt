package com.duoc.prestaaula.data.remote

/** Resultado de buscar un dispositivo en el catálogo en línea. */
data class DeviceSuggestion(
    val id: String,
    /** Nombre del modelo, por ejemplo "ThinkPad T14". */
    val name: String,
    val description: String,
    /** Fabricante, si el catálogo lo informa. */
    val brand: String?,
    /** Uno de los tipos de [com.duoc.prestaaula.domain.model.EquipmentTypes], si se pudo deducir. */
    val suggestedType: String?
)
