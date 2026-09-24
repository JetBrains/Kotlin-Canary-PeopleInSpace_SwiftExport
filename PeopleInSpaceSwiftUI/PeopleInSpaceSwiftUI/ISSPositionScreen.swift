import Foundation
import SwiftUI
import MapKit
import common


struct ISSPositionScreen: View {
    @State var viewModel = di.issPositionViewModel()
        
    var body: some View {
        NavigationView {
            VStack {
                NativeISSMapView(viewModel: viewModel)
            }
            .navigationBarTitle(Text("ISS Position"))
            .navigationBarTitleDisplayMode(.inline)
        }
    }
}
