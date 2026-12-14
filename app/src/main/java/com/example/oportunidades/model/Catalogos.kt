package com.example.oportunidades.model

// Opciones que se muestran en los selectores de los formularios
object
Catalogos {
    // Perfiles de usuario definidos en el caso
    const val EJECUTIVO = "Ejecutivo comercial"
    const val SUPERVISOR = "Supervisor comercial"
    const val ACTIVACIONES = "Gestión de activaciones"
    const val ADMINISTRADOR = "Administrador"

    val perfiles = listOf(EJECUTIVO, SUPERVISOR, ACTIVACIONES, ADMINISTRADOR)

    // Cuentas ficticias de prueba, una por perfil
    const val CLAVE_DEMO = "Demo2026"

    val usuariosDemo = listOf(
        Usuario(1, "Carla Demo", "ejecutivo@example.com", EJECUTIVO, "Comercial", "Santiago"),
        Usuario(2, "Rodrigo Demo", "supervisor@example.com", SUPERVISOR, "Comercial", "Santiago"),
        Usuario(3, "Valentina Demo", "activaciones@example.com", ACTIVACIONES, "Activaciones", "Santiago"),
        Usuario(4, "Camila Demo", "admin@example.com", ADMINISTRADOR, "Administración", "Santiago")
    )

    // Integrantes ficticios del equipo a los que se asigna una oportunidad
    val responsables = listOf("Carla Demo", "Rodrigo Demo", "Valentina Demo")

    // Decisiones del supervisor y el estado de gestión que registra cada una
    val decisiones = listOf(
        "Pendiente" to "Contacto pendiente",
        "En gestión" to "Contacto realizado",
        "Confirmada" to "Participación confirmada",
        "Descartada" to "Oportunidad descartada"
    )

    val estados = listOf(
        "Evento identificado",
        "Contacto pendiente",
        "Contacto realizado",
        "Propuesta enviada",
        "En espera de respuesta",
        "Participación confirmada",
        "Oportunidad descartada"
    )

    val eventos = listOf(
        "Evento corporativo",
        "Feria empresarial",
        "Actividad municipal",
        "Jornada de beneficios",
        "Feria institucional",
        "Actividad de trabajadores",
        "Activación comercial",
        "Otra instancia relevante"
    )

    val prioridades = listOf("Baja", "Media", "Alta")

    val potenciales = listOf("Bajo", "Medio", "Alto")

    val organizaciones = listOf(
        "Empresa",
        "Municipalidad",
        "Institución pública",
        "Institución privada",
        "Organizador de eventos",
        "Centro comercial",
        "Asociación",
        "Otra entidad"
    )

    val areas = listOf(
        "Eventos",
        "Activaciones",
        "Marketing",
        "Comunicaciones",
        "Recursos Humanos",
        "Bienestar",
        "Beneficios",
        "Administración"
    )

    val acciones = listOf(
        "Investigación inicial",
        "Búsqueda de contacto",
        "Primer contacto",
        "Envío de presentación",
        "Envío de propuesta",
        "Solicitud de antecedentes",
        "Reunión",
        "Llamada",
        "Seguimiento",
        "Recepción de respuesta",
        "Confirmación",
        "Cierre"
    )

    val resultados = listOf(
        "Activación realizada",
        "Activación cancelada",
        "Oportunidad cerrada"
    )

    val medios = listOf("Correo", "Teléfono", "Reunión")

    val estadosContacto = listOf("Pendiente", "Contactado", "Sin respuesta")
}
