# MiniActivitat 5 — ViewModel en Jetpack Compose

**Projecte:** `MyApplication3v2`
**Curs:** Desenvolupament d'Aplicacions Multiplataforma — Montserrat Sendín 2025/26
**Tecnologia:** Android · Kotlin · Jetpack Compose · ViewModel

---

## Descripció de la pràctica

Aquesta mini-activitat consisteix en implementar el component **ViewModel** d'Android Jetpack en una aplicació de dues pantalles. L'objectiu és separar la lògica de negoci de la interfície d'usuari, garantir la supervivència de l'estat davant canvis de configuració (com la rotació del dispositiu) i aplicar bones pràctiques d'encapsulació.

---

## Estructura del projecte

```
app/src/main/java/com/example/myapplication3v2/
│
├── MainActivity.kt         ← Pantalla principal (UI only)
├── MainViewModel.kt        ← ViewModel de la pantalla principal [NOU]
├── Activity2.kt            ← Pantalla de comiat (UI only)
└── GoodbyeViewModel.kt     ← ViewModel de la pantalla de comiat [NOU]
```

---

## Canvis implementats

### 1. Extracció dels ViewModels a fitxers propis

**Problema inicial:** Les classes `MainViewModel` i `GoodbyeViewModel` estaven definides dins dels mateixos fitxers que les seves activitats (`MainActivity.kt` i `Activity2.kt`). Això viola el principi de **Responsabilitat Única (SRP)**.

**Solució:** S'ha creat un fitxer `.kt` independent per a cada ViewModel.

| Fitxer creat | ViewModel que conté |
|---|---|
| `MainViewModel.kt` | `MainViewModel` |
| `GoodbyeViewModel.kt` | `GoodbyeViewModel` |

---

### 2. Encapsulació de l'estat amb `private set`

**Problema inicial:** Les propietats del ViewModel eren públicament mutables, cosa que permetia que qualsevol composable les pogués modificar directament des de fora del ViewModel:

```kotlin
// ❌ Abans — l'estat era públicament mutable
class MainViewModel : ViewModel() {
    var text by mutableStateOf("")
    var repetitions by mutableStateOf("")
    var message by mutableStateOf("Hello World!")
}
```

**Solució aplicada:** S'han declarat les propietats amb `private set` i s'han afegit funcions públiques per modificar l'estat. Només el ViewModel pot escriure directament sobre les seves propietats.

```kotlin
// ✅ Ara — encapsulació correcta amb private set
class MainViewModel : ViewModel() {
    var text by mutableStateOf("")
        private set
    var repetitions by mutableStateOf("")
        private set
    var message by mutableStateOf("Hello World!")
        private set

    fun updateText(newText: String) { text = newText }
    fun updateRepetitions(newRepetitions: String) { repetitions = newRepetitions }
    fun updateMessage(newMessage: String) { message = newMessage }
}
```

> **Per què és important?** Evita efectes secundaris inesperats. La UI només pot *llegir* el estat i *notificar* al ViewModel que vol un canvi. El ViewModel sempre controla la lògica de mutació.

---

### 3. Patró Stateful / Stateless a la UI

S'ha aplicat la separació entre composables **Stateful** (que coneixen el ViewModel) i **Stateless** (que només reben dades i lambdes), seguint el principi de **State Hoisting (Elevació d'estat)**.

**`MainActivity.kt` — GreetingScreen:**
- `GreetingScreenStateful`: instancia el `MainViewModel` i li passa dades i callbacks a fills.
- `GreetingScreenStateless`: rep valors i lambdes per paràmetre, sense saber res del ViewModel.

```kotlin
// Stateful — coneix el ViewModel
@Composable
fun GreetingScreenStateful(viewModel: MainViewModel = viewModel()) {
    GreetingScreenStateless(
        message = viewModel.message,
        onTextChange = { viewModel.updateText(it) },
        // ...
    )
}

// Stateless — no sap res del ViewModel, fàcilment testejable i reutilitzable
@Composable
fun GreetingScreenStateless(
    message: String,
    onTextChange: (String) -> Unit,
    // ...
) { /* UI */ }
```

---

### 4. Navegació entre activitats amb retorn de resultat

La comunicació entre les dues pantalles es fa mitjançant `Intent` i el sistema de resultat d'activitats (`ActivityResultContract`), sense perdre l'estat del ViewModel.

**Flux de dades:**

```
MainScreen
  │── putExtra("text", ...) ──────────────────► Activity2
  │── putExtra("repetitions", ...)              │
  │                                             │── GoodbyeViewModel.initialize(text, reps)
  │                                             │── Construeix el missatge repetit
  │◄── byeMessage (RESULT_OK) ─────────────────┘
  │── MainViewModel.updateMessage(byeMessage)
```

- `rememberLauncherForActivityResult` gestiona el retorn des de `Activity2`.
- `GoodbyeViewModel.initialize()` comprova `message.isEmpty()` per no reinicialitzar en rotació.

---

### 5. Supervivència davant canvis de configuració

Gràcies al ViewModel, l'estat de l'aplicació **sobreviu a la rotació del dispositiu**. Sense ViewModel, cada rotació destrueix i recrea l'Activity, perdent totes les dades de la UI.

| Escenari | Sense ViewModel | Amb ViewModel ✅ |
|---|---|---|
| Rotació del dispositiu | Perd el text introduït | L'estat es conserva |
| Rotació a Activity2 | Regenera el missatge | Mostra el missatge ja construït |
| Back + re-entrada | Perd el resultat rebut | Conserva el missatge retornat |

---

## Resum de fitxers modificats

| Fitxer | Operació | Descripció |
|---|---|---|
| `MainViewModel.kt` | **CREAT** | ViewModel de la pantalla principal amb `private set` |
| `GoodbyeViewModel.kt` | **CREAT** | ViewModel de la pantalla de comiat amb lògica `initialize()` |
| `MainActivity.kt` | **MODIFICAT** | Eliminada la classe `MainViewModel`, actualitzades crides a funcions d'update |
| `Activity2.kt` | **MODIFICAT** | Eliminada la classe `GoodbyeViewModel`, eliminat import `ViewModel` |

---

## Conceptes de ViewModel aplicats

- ✅ `ViewModel` com a *data holder* conscient del cicle de vida
- ✅ `mutableStateOf` per a estat observable desde Compose
- ✅ `private set` per a encapsulació correcta (Setter Privat)
- ✅ `viewModel()` per a instanciació en composables
- ✅ State Hoisting (Stateful/Stateless)
- ✅ Un fitxer `.kt` per classe (SRP)
- ✅ Lògica de negoci fora de composables (no es criden funcions que modifiquin l'estat directament al cos d'un `@Composable`)
