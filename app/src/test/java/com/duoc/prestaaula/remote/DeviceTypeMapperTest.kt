package com.duoc.prestaaula.remote

import com.duoc.prestaaula.data.remote.DeviceTypeMapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeviceTypeMapperTest {
    @Test fun notebook() = assertEquals("Notebook", DeviceTypeMapper.infer("laptop de Lenovo"))
    @Test fun notebookConTildes() = assertEquals("Notebook", DeviceTypeMapper.infer("Computadora Portátil"))
    @Test fun tablet() = assertEquals("Tablet", DeviceTypeMapper.infer("tablet computer"))
    @Test fun proyector() = assertEquals("Proyector", DeviceTypeMapper.infer("video projector"))
    @Test fun parlante() = assertEquals("Parlante", DeviceTypeMapper.infer("altavoz inalámbrico"))
    @Test fun hdmiTienePrioridad() = assertEquals("Cable HDMI", DeviceTypeMapper.infer("cable HDMI para proyector"))
    @Test fun variosTextos_usaCualquieraQueCoincida() = assertEquals("Tablet", DeviceTypeMapper.infer(null, "", "tableta"))
    @Test fun sinCoincidencia_devuelveNull() = assertNull(DeviceTypeMapper.infer("película de 1999"))
    @Test fun vacio_devuelveNull() = assertNull(DeviceTypeMapper.infer())
}
