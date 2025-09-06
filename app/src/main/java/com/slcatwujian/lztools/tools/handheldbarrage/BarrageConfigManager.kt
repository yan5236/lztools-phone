package com.slcatwujian.lztools.tools.handheldbarrage

object BarrageConfigManager {
    private var _currentConfig: BarrageConfig = BarrageConfig()
    
    fun setConfig(config: BarrageConfig) {
        _currentConfig = config
    }
    
    fun getCurrentConfig(): BarrageConfig = _currentConfig
}