import SwiftUI
import common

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
