import SwiftUI
import common

// Swift Export exposes Kotlin declarations under their package namespaces. `flattenPackage` only
// flattens `dev.johnoreilly.common` itself, so its subpackages surface as the top-level typealiases
// `viewmodel`, `remote`, `ui` and `di`. These aliases keep the call sites reading the same way they
// did under the Objective-C export.
typealias PersonListViewModel = common.viewmodel.PersonListViewModel
typealias ISSPositionViewModel = common.viewmodel.ISSPositionViewModel
typealias PersonListUiState = common.viewmodel.PersonListUiState
typealias Assignment = common.remote.Assignment
typealias IssPosition = common.remote.IssPosition

// Replacement for SKIE's `Observing`, which is unavailable here (`skie { isEnabled = false }`, and
// Swift Export ships no equivalent). Backed by Swift Export's own coroutine support: a StateFlow
// exposes `value` for the current element and `asAsyncSequence()` for subsequent ones.
struct Observing<Value, Content: View>: View {
    private let flow: any KotlinTypedStateFlow<Value>
    private let content: (Value) -> Content
    @State private var value: Value

    init(
        _ flow: any KotlinTypedStateFlow<Value>,
        @ViewBuilder content: @escaping (Value) -> Content
    ) {
        self.flow = flow
        self.content = content
        _value = State(initialValue: flow.value)
    }

    var body: some View {
        content(value)
            .task {
                // Collection bridges Kotlin exceptions, so the sequence is throwing.
                do {
                    for try await next in flow.asAsyncSequence() {
                        value = next
                    }
                } catch is CancellationError {
                    // view went away
                } catch {
                    print("Observing: flow collection failed: \(error)")
                }
            }
    }
}

// Replacement for SKIE's `onEnum(of:)`. Swift Export maps the sealed class to an open class with
// nested subclasses, so the exhaustive `switch` is recovered by mapping those onto a Swift enum.
extension PersonListUiState {
    enum Case {
        case loading
        case error(String)
        case success([Assignment])
    }

    var asCase: Case {
        switch self {
        case let success as PersonListUiState.Success: .success(success.result)
        case let error as PersonListUiState.Error: .error(error.message)
        default: .loading
        }
    }
}
