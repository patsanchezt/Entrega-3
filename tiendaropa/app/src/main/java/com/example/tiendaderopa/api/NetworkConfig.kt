package com.example.tiendaderopa.api

/**
 * Configuración centralizada de red para la aplicación
 * 
 * Este objeto gestiona las URLs base para diferentes entornos de ejecución.
 */
object NetworkConfig {
    
    /**
     * Tipo de ambiente de ejecución
     */
    enum class Environment {
        /**
         * VS Code Port Forwarding - localhost
         * Usar cuando la API está expuesta via VS Code port forwarding
         */
        VSCODE_FORWARDING,
        
        /**
         * Emulador Android - 10.0.2.2
         * Usar cuando se ejecuta en emulador de Android
         */
        EMULATOR,
        
        /**
         * Dispositivo físico - IP Local
         * Usar cuando se ejecuta en dispositivo físico en la misma red
         */
        PHYSICAL_DEVICE,
        
        /**
         * Producción - HTTPS
         * Usar para servidor de producción
         */
        PRODUCTION
    }
    
    /**
     * CONFIGURACIÓN ACTUAL - CAMBIAR SEGÚN TU ENTORNO
     * 
     * Para VS Code Port Forwarding: Environment.VSCODE_FORWARDING
     * Para Emulador: Environment.EMULATOR
     * Para Dispositivo Físico: Environment.PHYSICAL_DEVICE
     * Para Producción: Environment.PRODUCTION
     */
    private val currentEnvironment = Environment.VSCODE_FORWARDING
    
    /**
     * Puerto de la API (por defecto 8080)
     */
    private const val API_PORT = 8080
    
    /**
     * IP local para dispositivos físicos
     * Obtener con: ipconfig (Windows) o ifconfig (Mac/Linux)
     */
    private const val LOCAL_IP = "192.168.1.10"
    
    /**
     * Dominio de producción
     */
    private const val PRODUCTION_DOMAIN = "tu-dominio.com"
    
    /**
     * Obtiene la URL base según el ambiente configurado
     */
    fun getBaseUrl(): String {
        return when (currentEnvironment) {
            Environment.VSCODE_FORWARDING -> {
                // VS Code Port Forwarding usa localhost
                // Funciona tanto en emulador como en dispositivo físico
                // cuando se hace port forwarding desde VS Code
                "https://76x0mst1-8080.brs.devtunnels.ms/api/"
            }
            
            Environment.EMULATOR -> {
                // 10.0.2.2 es la IP especial del emulador para acceder
                // al localhost del host (tu computadora)
                "http://10.0.2.2:$API_PORT/api/"
            }
            
            Environment.PHYSICAL_DEVICE -> {
                // IP local de tu computadora en la red
                // Asegúrate de estar en la misma red WiFi
                "http://$LOCAL_IP:$API_PORT/api/"
            }
            
            Environment.PRODUCTION -> {
                // Servidor de producción con HTTPS
                "https://$PRODUCTION_DOMAIN/api/"
            }
        }
    }
    
    /**
     * Obtiene el ambiente actual configurado
     */
    fun getCurrentEnvironment(): Environment = currentEnvironment
    
    /**
     * Verifica si está en modo desarrollo (no producción)
     */
    fun isDevelopment(): Boolean = currentEnvironment != Environment.PRODUCTION
    
    /**
     * Obtiene el timeout de conexión en segundos
     */
    fun getConnectionTimeout(): Long = if (isDevelopment()) 30 else 15
    
    /**
     * Obtiene el timeout de lectura en segundos
     */
    fun getReadTimeout(): Long = if (isDevelopment()) 30 else 15
    
    /**
     * Obtiene el timeout de escritura en segundos
     */
    fun getWriteTimeout(): Long = if (isDevelopment()) 30 else 15
}
