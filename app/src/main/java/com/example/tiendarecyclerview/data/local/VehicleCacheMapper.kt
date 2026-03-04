package com.example.tiendarecyclerview.data.local

import com.example.tiendarecyclerview.data.local.entity.VehicleCacheEntity
import com.example.tiendarecyclerview.domain.models.Coche

object VehicleCacheMapper {

    fun fromCoche(coche: Coche, cacheType: String, ownerUserId: String): VehicleCacheEntity {
        return VehicleCacheEntity(
            id = coche.id,
            cacheType = cacheType,
            ownerUserId = ownerUserId,
            marca = coche.marca,
            modelo = coche.modelo,
            ano = coche.ano,
            precio = coche.precio,
            kilometros = coche.kilometros,
            potencia = coche.potencia,
            imagen = coche.image,
            status = coche.status,
            userId = coche.userId
        )
    }

    fun toCoche(entity: VehicleCacheEntity): Coche {
        return Coche(
            id = entity.id,
            marca = entity.marca,
            modelo = entity.modelo,
            ano = entity.ano,
            precio = entity.precio,
            kilometros = entity.kilometros,
            potencia = entity.potencia,
            image = entity.imagen,
            status = entity.status,
            userId = entity.userId
        )
    }
}
