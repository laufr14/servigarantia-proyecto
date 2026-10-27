package com.nalix.servigarantia.dominio.modelo

enum class EstadoGarantia {
    RECEIVED,
    UNDER_REVIEW,
    APPROVED,
    REJECTED,
    SENT_TO_SERVICE,
    RECEIVED_BY_SERVICE,
    DIAGNOSIS,
    IN_REPAIR,
    WAITING,
    REPAIRED,
    REPLACED,
    RETURNED_TO_STORE,
    CUSTOMER_NOTIFIED,
    CLOSED
}