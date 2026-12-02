// Draws fastlane/review/demo-codes.png, the demo codes App Review scans, with Core Image:
// swift fastlane/review/demo-codes.swift fastlane/review/demo-codes.png (fictitious data only)
import AppKit
import CoreImage

func code(_ filter: String, _ text: String, _ size: CGFloat, height: CGFloat? = nil) -> NSImage {
    let f = CIFilter(name: filter)!
    f.setValue(text.data(using: .utf8), forKey: "inputMessage")
    if filter == "CIQRCodeGenerator" { f.setValue("M", forKey: "inputCorrectionLevel") }
    if filter == "CICode128BarcodeGenerator" { f.setValue(0, forKey: "inputQuietSpace") }
    let out = f.outputImage!
    let sx = size / out.extent.width, sy = (height ?? size) / out.extent.height
    let scaled = out.transformed(by: CGAffineTransform(scaleX: sx, y: sy))
    let rep = NSCIImageRep(ciImage: scaled)
    let img = NSImage(size: rep.size); img.addRepresentation(rep); return img
}

let items: [(String, String, NSImage)] = [
    ("Website (QR code)", "https://ludoskyle.github.io/Scanny/", code("CIQRCodeGenerator", "https://ludoskyle.github.io/Scanny/", 420)),
    ("Wi-Fi network (QR code)", "Network: Scanny Demo, WPA, password: demo1234", code("CIQRCodeGenerator", "WIFI:T:WPA;S:Scanny Demo;P:demo1234;;", 420)),
    ("Contact card (QR code)", "Jane Appleseed, Example Inc.", code("CIQRCodeGenerator", "BEGIN:VCARD\nVERSION:3.0\nN:Appleseed;Jane;;;\nFN:Jane Appleseed\nORG:Example Inc.\nTEL;TYPE=CELL:+1 555 0100\nEMAIL:jane@example.com\nEND:VCARD", 420)),
    ("Text (QR code)", "Hello from Scanny!", code("CIQRCodeGenerator", "Hello from Scanny!", 420)),
]
let barcode = code("CICode128BarcodeGenerator", "SCANNY-2024", 900, height: 220)

let W: CGFloat = 1240, H: CGFloat = 1754   // A4 at 150 dpi
let rep = NSBitmapImageRep(bitmapDataPlanes: nil, pixelsWide: Int(W), pixelsHigh: Int(H), bitsPerSample: 8, samplesPerPixel: 4, hasAlpha: true, isPlanar: false, colorSpaceName: .deviceRGB, bytesPerRow: 0, bitsPerPixel: 0)!
NSGraphicsContext.saveGraphicsState()
let ctx = NSGraphicsContext(bitmapImageRep: rep)!
ctx.imageInterpolation = .none
NSGraphicsContext.current = ctx
NSColor.white.setFill(); NSRect(x: 0, y: 0, width: W, height: H).fill()

func text(_ s: String, _ x: CGFloat, _ yTop: CGFloat, _ size: CGFloat, bold: Bool = false, width: CGFloat) {
    let p = NSMutableParagraphStyle(); p.alignment = .center
    let a: [NSAttributedString.Key: Any] = [.font: bold ? NSFont.boldSystemFont(ofSize: size) : NSFont.systemFont(ofSize: size), .foregroundColor: NSColor.black, .paragraphStyle: p]
    NSString(string: s).draw(in: NSRect(x: x, y: H - yTop - size * 2.6, width: width, height: size * 2.6), withAttributes: a)
}
text("Scanny – demo codes for App Review", 0, 50, 40, bold: true, width: W)
text("Show this page on another screen or print it, then point the scan screen of Scanny at a code.", 60, 120, 24, width: W - 120)

let colW = W / 2
for (i, item) in items.enumerated() {
    let col = CGFloat(i % 2), row = CGFloat(i / 2)
    let x = col * colW, top: CGFloat = 220 + row * 610
    text(item.0, x, top, 28, bold: true, width: colW)
    item.2.draw(in: NSRect(x: x + (colW - 420) / 2, y: H - top - 70 - 420, width: 420, height: 420))
    text(item.1, x + 20, top + 500, 20, width: colW - 40)
}
let btop: CGFloat = 1440
text("Barcode (Code 128)", 0, btop, 28, bold: true, width: W)
barcode.draw(in: NSRect(x: (W - 900) / 2, y: H - btop - 70 - 180, width: 900, height: 180))
text("SCANNY-2024", 0, btop + 255, 22, width: W)
NSGraphicsContext.restoreGraphicsState()
try! rep.representation(using: .png, properties: [:])!.write(to: URL(fileURLWithPath: CommandLine.arguments[1]))
