# FinanceZ — Trazabilidad Financiera Personal (Android)

Aplicación nativa Android enfocada en el registro diario y mensual de flujos financieros personales (gastos e ingresos) y la trazabilidad patrimonial sin fricción. Diseñada bajo un enfoque **Local-First**, **100% manual**, con **aritmética determinista** y adaptada a la realidad financiera colombiana (GMF 4x1000, Retención en la Fuente, Cajitas de Alto Rendimiento E.A., Tarjetas de Crédito con causación diferida al pago y Operaciones Multimoneda con TRM histórica).

---

## 1. Filosofía del Producto

- **Registro Diario de Flujos y Visibilidad Patrimonial sin Fricción:** El objetivo principal de FinanceZ no es restringir el gasto mediante presupuestos artificiales ni obligar al usuario a cargar todo su patrimonio antes de empezar, sino registrar con baja fricción los gastos e ingresos del día a día y mes a mes, complementado con claridad sobre los fondos registrados. Permite responder tres preguntas clave en cualquier instante:
  1. ¿Cuánto dinero real salió este mes?
  2. ¿Cuánto dinero real entró este mes?
  3. ¿Cómo está distribuido mi patrimonio registrado hoy?
- **Usabilidad sobre Bloqueos Artificiales:** Un gasto cotidiano puede pagarse con dinero proveniente de fondos aún no registrados en la aplicación. Por ello, las salidas de dinero se registran libremente sin bloqueos por saldo insuficiente, reflejando de forma transparente un saldo negativo cuando el gasto supera el saldo registrado en la cuenta.
- **Privacidad Absoluta (Offline-First):** Cero servidores externos, cero cuentas en la nube, cero telemetría y cero consumo de APIs en el MVP.
- **Control Manual de Baja Fricción:** El usuario registra cada movimiento y define la TRM exacta de sus conversiones cambiarias.

---

## 2. Reglas de Negocio Invariantes

### 2.1 Espacios y Tipos de Cuenta

1. **Liquidez (`LIQUID`):** Efectivo, cuentas de ahorro/corriente y depósitos electrónicos (ej. Bancolombia, Nu Cuenta). Configurables como **Exentas o No Exentas de GMF (4x1000)**.
2. **Cajitas de Rendimiento (`YIELD_BOX`):** Bolsillos remunerados con tasa Efectiva Anual (`E.A.`), capitalización configurable (`DAILY` o `MONTHLY`) y aplicación obligatoria de Retención en la Fuente (ej. 7%) cuando corresponda.
3. **Inversiones (`INVESTMENT`):** Cuentas de bróker (ej. XTB) gestionadas por saldo íntegro en su moneda nativa (`USD` o `COP`).
4. **Tarjetas de Crédito (`CREDIT_CARD`):** Instrumentos de deuda con cupo total, día de corte (`cutOffDay`) y día de pago (`dueDay`).

### 2.2 Flujo Contable de Tarjetas de Crédito (Causación al Pago)

- **Adquisición (Compra con TC):** Al comprar un bien (a 1 o $N$ cuotas sin intereses), el monto **NO se suma a los Gastos del Mes**. Únicamente reduce el cupo disponible, incrementa el pasivo (deuda pendiente) y genera el plan de cuotas asociado a su categoría original.
- **Pago de Cuota / Corte:** El gasto real del mes se reconoce **únicamente cuando el dinero sale de una cuenta líquida para pagar la cuota**. En ese momento:
  1. Disminuye el saldo de la cuenta líquida origen (aplicando 4x1000 si no es exenta).
  2. Disminuye la deuda de la tarjeta de crédito.
  3. Se impacta el indicador de **Gastos del Mes** bajo la categoría original de la compra.

### 2.3 Motor de Rendimientos (`E.A.`) y Conciliación

- Conversión matemática de Tasa Efectiva Anual a tasa periódica:
  - Diaria: $r_d = (1 + \text{EA})^{1/365} - 1$
  - Mensual: $r_m = (1 + \text{EA})^{1/12} - 1$
- Descuento automático de retención en la fuente sobre el rendimiento bruto generado.
- Incluye operación de **Reconciliación Manual** para ajustar diferencias de redondeo bancario sin alterar el flujo de ingresos operativos.

### 2.4 Multimoneda y TRM Histórica

- El patrimonio general nunca mezcla divisas arbitrariamente: se presenta separado por moneda (**Patrimonio Neto COP** y **Patrimonio Neto USD**).
- Toda transferencia entre cuentas de distinta moneda almacena la **TRM exacta de ejecución** ingresada por el usuario en esa fecha.

---

## 3. Stack Tecnológico

| Capa | Tecnología | Justificación Técnica |
| :--- | :--- | :--- |
| **Lenguaje** | Kotlin 2.0.21 / JDK 23 | Tipado fuerte, corrutinas nativas y Android SDK 35 (minSdk 26). |
| **UI** | Jetpack Compose + Material 3 (BOM 2024.10.01) | UI 100% declarativa, tokens de color/tipografía semánticos (Creato Display). |
| **Persistencia** | Room 2.6.1 + DataStore Preferences 1.1.1 | Local-first en SQLite nativo con DAOs reactivos (`Flow`) y almacenamiento de preferencias offline. |
| **Inyección (DI)** | Inyección Manual (`AppContainer`) | Contenedor inmutable y liviano sin librerías pesadas ni overhead de compilación. |
| **Navegación** | Navigation Compose | Orquestación modular y desacoplada vía interfaces `FeatureNavGraph`. |
| **Testing** | JUnit 4 + Kotlin Coroutines Test | Tests unitarios rápidos sin emulador para repositorios, validaciones puras y ViewModels. |

---

## 4. Arquitectura del Sistema

El proyecto sigue una arquitectura modularizada por features bajo el principio de Abierto/Cerrado (OCP), evitando dependencias circulares y código innecesario:

```text
app/src/main/kotlin/com/personal/financez/
├── AppContainer.kt                   # Inyección manual inmutable (Context, Database, Preferences)
├── FinanceZApplication.kt           # Inicializador de la aplicación
├── MainActivity.kt                  # Host pasivo (~20 líneas) con clearFocusOnTap global
├── core/
│   ├── utils/                       # Utilidades puras (CurrencyCatalog, CurrencyFormatter, TextUtils)
│   └── validations/                 # Validadores puros (AmountValidators, PercentageValidators, TextValidators)
├── data/
│   ├── local/                       # Room: Entities, DAOs y FinanceZDatabase
│   └── repository/                  # Repositorios (AccountRepository, UserPreferencesRepository)
└── ui/
    ├── components/                  # Componentes compartidos globales (CurrencyCatalogSheet, CurrencyCodeFlag, CurrencyItem, PillSelector, TextField, TopBar)
    ├── navigation/                  # FeatureNavGraph y AppNavHost (orquestador de rutas)
    ├── onboarding/                  # Feature de bienvenida y selección de divisa base
    ├── dashboard/                   # Feature de resumen patrimonial y tarjetas de cuentas
    └── account/                     # Feature de creación y gestión de cuentas
```
