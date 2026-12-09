import AppKit
import CoreText
import Foundation
import ImageIO

struct Block: Decodable {
    let kind: String
    let level: Int?
    let text: String?
    let rows: [[String]]?
    let path: String?
    let highlights: [Int]?
    let language: String?
}

struct Page: Decodable {
    let landscape: Bool
    let blocks: [Block]
}

let paper = CGSize(width: 595.2756, height: 841.8898)
let ink = NSColor(srgbRed: 0.09, green: 0.17, blue: 0.21, alpha: 1)
let bodyInk = NSColor(srgbRed: 0.16, green: 0.22, blue: 0.25, alpha: 1)
let teal = NSColor(srgbRed: 0.08, green: 0.32, blue: 0.32, alpha: 1)
let muted = NSColor(srgbRed: 0.27, green: 0.36, blue: 0.40, alpha: 1)
let rule = NSColor(srgbRed: 0.75, green: 0.82, blue: 0.82, alpha: 1)
let tint = NSColor(srgbRed: 0.94, green: 0.97, blue: 0.96, alpha: 1)
let codeBackground = NSColor(srgbRed: 0.96, green: 0.97, blue: 0.98, alpha: 1)
let highlight = NSColor(srgbRed: 0.91, green: 0.94, blue: 0.85, alpha: 1)
let keywordInk = NSColor(srgbRed: 0.32, green: 0.22, blue: 0.57, alpha: 1)
let valueInk = NSColor(srgbRed: 0.59, green: 0.23, blue: 0.10, alpha: 1)
let hyperlinkKey = NSAttributedString.Key("ReportURL")

func font(_ size: CGFloat, bold: Bool = false, monospace: Bool = false) -> NSFont {
    let family = monospace ? "Menlo-Regular" : (bold ? "Thonburi-Bold" : "Thonburi")
    guard let actual = NSFont(name: family, size: size) else {
        fatalError("Missing font: \(family)")
    }
    return actual
}

let inlineMarkup = try! NSRegularExpression(pattern: #"\[([^\]]+)\]\(([^)]+)\)|\*\*([^*]+)\*\*|`([^`]+)`"#)
let syntax = try! NSRegularExpression(pattern: #""(?:\\.|[^"\\])*"|//.*$|\b(?:public|private|protected|abstract|final|static|class|interface|extends|implements|return|new|if|else|for|while|continue|break|throw|throws|try|void|int|double|long|boolean|null|true|false|super|this|var)\b|\b\d+(?:\.\d+)?\b|@[A-Za-z]+\b"#)

func formatted(_ text: String, size: CGFloat, color: NSColor, bold: Bool = false) -> NSAttributedString {
    let result = NSMutableAttributedString()
    let source = text as NSString
    let base: [NSAttributedString.Key: Any] = [.font: font(size, bold: bold), .foregroundColor: color]
    var cursor = 0
    for match in inlineMarkup.matches(in: text, range: NSRange(location: 0, length: source.length)) {
        if cursor < match.range.location {
            result.append(NSAttributedString(string: source.substring(with: NSRange(location: cursor, length: match.range.location - cursor)), attributes: base))
        }
        var attrs = base
        let value: String
        if match.range(at: 1).location != NSNotFound {
            value = source.substring(with: match.range(at: 1))
            let destination = source.substring(with: match.range(at: 2))
            attrs[.foregroundColor] = teal
            if destination.hasPrefix("https://") {
                attrs[hyperlinkKey] = destination
                attrs[.underlineStyle] = NSUnderlineStyle.single.rawValue
            }
        } else if match.range(at: 3).location != NSNotFound {
            value = source.substring(with: match.range(at: 3))
            attrs[.font] = font(size, bold: true)
        } else {
            value = source.substring(with: match.range(at: 4))
            attrs[.font] = font(size * 0.82, monospace: true)
        }
        result.append(NSAttributedString(string: value, attributes: attrs))
        cursor = NSMaxRange(match.range)
    }
    if cursor < source.length {
        result.append(NSAttributedString(string: source.substring(from: cursor), attributes: base))
    }
    return result
}

func coloredCode(_ text: String, size: CGFloat, language: String) -> NSAttributedString {
    let result = NSMutableAttributedString(string: text, attributes: [.font: font(size, monospace: true), .foregroundColor: ink])
    if language == "java" {
        let source = text as NSString
        for token in syntax.matches(in: text, range: NSRange(location: 0, length: source.length)) {
            let value = source.substring(with: token.range)
            let color = value.hasPrefix("//") ? muted : (value.hasPrefix("\"") || value.first?.isNumber == true ? valueInk : keywordInk)
            result.addAttribute(.foregroundColor, value: color, range: token.range)
        }
        if let separator = text.range(of: "|") {
            result.addAttribute(.foregroundColor, value: muted, range: NSRange(text.startIndex..<separator.upperBound, in: text))
        }
    }
    return result
}

final class Figure {
    let size: CGSize
    let image: CGImage?
    let pdf: CGPDFDocument?
    init(path: String) {
        let url = URL(fileURLWithPath: path)
        if url.pathExtension == "pdf", let document = CGPDFDocument(url as CFURL), let page = document.page(at: 1) {
            self.size = page.getBoxRect(.mediaBox).size
            self.pdf = document
            self.image = nil
        } else if let source = CGImageSourceCreateWithURL(url as CFURL, nil),
                  let image = CGImageSourceCreateImageAtIndex(source, 0, nil) {
            self.size = CGSize(width: CGFloat(image.width), height: CGFloat(image.height))
            self.pdf = nil
            self.image = image
        } else {
            fatalError("Cannot read \(path)")
        }
    }
}

var figures: [String: Figure] = [:]
func loadFigure(path: String) -> Figure {
    if let figure = figures[path] { return figure }
    let figure = Figure(path: path)
    figures[path] = figure
    return figure
}

final class Layout {
    let width: CGFloat
    let height: CGFloat
    let margin: CGFloat = 47
    let scale: CGFloat
    let context: CGContext?
    let page: Int
    let shotCount: Int
    var y: CGFloat

    init(page: Int, size: CGSize, scale: CGFloat, context: CGContext?, shotCount: Int) {
        width = size.width
        height = size.height
        self.scale = scale
        self.context = context
        self.page = page
        self.shotCount = shotCount
        y = page == 1 ? 153 : 64
    }

    var content: CGFloat { width - 2 * margin }
    let bottom: CGFloat = 53

    func fill(_ x: CGFloat, _ top: CGFloat, _ w: CGFloat, _ h: CGFloat, _ color: NSColor) {
        guard let ctx = context else { return }
        ctx.setFillColor(color.cgColor)
        ctx.fill(CGRect(x: x, y: height - top - h, width: w, height: h))
    }

    @discardableResult func draw(_ text: NSAttributedString, x: CGFloat, top: CGFloat, width: CGFloat,
                                 leading: CGFloat, center: Bool = false) -> CGFloat {
        if text.length == 0 { return leading }
        let setter = CTTypesetterCreateWithAttributedString(text)
        var cursor = 0
        var lineTop = top
        while cursor < text.length {
            let next = CTTypesetterSuggestLineBreak(setter, cursor, Double(width))
            let count = max(1, next > 0 ? next : CTTypesetterSuggestClusterBreak(setter, cursor, Double(width)))
            let line = CTTypesetterCreateLine(setter, CFRange(location: cursor, length: count))
            var ascent: CGFloat = 0
            var descent: CGFloat = 0
            let measured = CGFloat(CTLineGetTypographicBounds(line, &ascent, &descent, nil))
            let actual = max(leading, ascent + descent + 0.8)
            let offset = center ? max(0, (width - measured) / 2) : 0
            let baseline = height - lineTop - (actual + ascent - descent) / 2
            if let ctx = context {
                ctx.textMatrix = .identity
                ctx.textPosition = CGPoint(x: x + offset, y: baseline)
                CTLineDraw(line, ctx)
                for run in CTLineGetGlyphRuns(line) as! [CTRun] {
                    let attrs = CTRunGetAttributes(run) as NSDictionary
                    if let address = attrs[hyperlinkKey.rawValue] as? String, let url = URL(string: address) {
                        let left = CGFloat(CTLineGetOffsetForStringIndex(line, CTRunGetStringRange(run).location, nil))
                        let advance = CGFloat(CTRunGetTypographicBounds(run, CFRange(location: 0, length: 0), nil, nil, nil))
                        ctx.setURL(url as CFURL, for: CGRect(x: x + offset + left, y: baseline - descent, width: advance, height: ascent + descent))
                    }
                }
            }
            lineTop += actual
            cursor += count
        }
        return lineTop - top
    }

    func label(_ value: String, size: CGFloat, leading: CGFloat, color: NSColor,
               bold: Bool = false, gap: CGFloat = 0, center: Bool = false, indent: CGFloat = 0) {
        let value = formatted(value, size: size * scale, color: color, bold: bold)
        y += draw(value, x: margin + indent, top: y, width: content - indent, leading: leading * scale, center: center)
        y += gap * scale
    }

    func table(_ rows: [[String]], toc: Bool = false) {
        guard let head = rows.first else { return }
        let fractions: [CGFloat]
        switch head.count {
        case 2:
            fractions = toc ? [0.87, 0.13] : [0.26, 0.74]
        case 3:
            fractions = [0.25, 0.24, 0.51]
            if head[0] == "ไฟล์ในเกม" {
                tableRows(rows, fractions: [0.32, 0.36, 0.32], toc: toc)
                return
            }
        case 4:
            fractions = [0.17, 0.22, 0.25, 0.36]
        default:
            fractions = head.first == "เวฟ" ? [0.12, 0.26, 0.23, 0.24, 0.15] : [0.62, 0.095, 0.095, 0.095, 0.095]
        }
        tableRows(rows, fractions: fractions, toc: toc)
    }

    func tableRows(_ rows: [[String]], fractions: [CGFloat], toc: Bool) {
        let padding = 7 * scale
        for (rowIndex, row) in rows.enumerated() {
            guard row.count == fractions.count else { fatalError("Uneven table on page \(page): \(row)") }
            let color: NSColor = rowIndex == 0 ? .white : bodyInk
            let text = row.map { formatted($0, size: (toc ? 13.4 : 11.6) * scale, color: color, bold: rowIndex == 0) }
            let line = (toc ? 18.1 : 15.0) * scale
            let usable = fractions.map { $0 * content - 2 * padding }
            let heights = zip(text, usable).map { m, w in
                measure(m, width: w, leading: line)
            }
            let rowHeight = (heights.max() ?? line) + (toc ? 9 : 7) * scale
            if rowIndex == 0 || rowIndex % 2 == 0 {
                fill(margin, y, content, rowHeight, rowIndex == 0 ? teal : tint)
            }
            var left = margin
            for column in row.indices {
                let centered = (toc && column == 1) || (row.count == 5 && column > 0)
                draw(text[column], x: left + padding, top: y + (rowHeight - heights[column]) / 2, width: usable[column], leading: line, center: centered)
                left += fractions[column] * content
            }
            if toc, rowIndex > 0, let pageNumber = Int(row[1]), let ctx = context {
                ctx.setDestination("p\(pageNumber)" as CFString, for: CGRect(x: margin, y: height - y - rowHeight, width: content, height: rowHeight))
            }
            y += rowHeight
        }
        fill(margin, y, content, 0.55, rule)
        y += 12 * scale
    }

    func measure(_ string: NSAttributedString, width: CGFloat, leading: CGFloat) -> CGFloat {
        if context == nil { return draw(string, x: 0, top: 0, width: width, leading: leading) }
        return Layout(page: page, size: CGSize(width: self.width, height: height), scale: scale,
                      context: nil, shotCount: shotCount).draw(string, x: 0, top: 0, width: width, leading: leading)
    }

    func code(_ value: String, language: String, highlights: [Int]) {
        let lines = value.components(separatedBy: "\n")
        let step = 10.8 * scale
        let size = 8.4 * scale
        let strings = lines.map { coloredCode($0, size: size, language: language) }
        let heights = strings.map { measure($0, width: content - 18, leading: step) }
        let startingY = y
        fill(margin, startingY, content, heights.reduce(0, +) + 12 * scale, codeBackground)
        y += 6 * scale
        for (index, string) in strings.enumerated() {
            let number = Int(lines[index].split(separator: "|", maxSplits: 1).first?.trimmingCharacters(in: .whitespaces) ?? "")
            if let number, highlights.contains(number) {
                fill(margin, y, content, heights[index], highlight)
            }
            draw(string, x: margin + 9, top: y, width: content - 18, leading: step)
            y += heights[index]
        }
        y += 12 * scale
    }

    func drawFigure(_ figure: Figure, box: CGRect) {
        guard let ctx = context else { return }
        ctx.saveGState()
        ctx.interpolationQuality = .high
        if let image = figure.image {
            ctx.draw(image, in: box)
        } else if let page = figure.pdf?.page(at: 1) {
            ctx.concatenate(page.getDrawingTransform(.mediaBox, rect: box, rotate: 0, preserveAspectRatio: true))
            ctx.drawPDFPage(page)
        }
        ctx.restoreGState()
    }

    func figure(_ item: Block) {
        let path = item.path!
        let figure = loadFigure(path: path)
        let isShot = path.contains("/screenshots/")
        let diagram = URL(fileURLWithPath: path).deletingPathExtension().lastPathComponent
        let cap: CGFloat
        switch diagram {
        case "architecture": cap = 230
        case "packages": cap = 188
        case "game-loop": cap = 333
        case "pause-settings": cap = 155
        default: cap = isShot ? (shotCount > 1 ? 230 : 275) : 234
        }
        let ratio = min(content / figure.size.width, cap * scale / figure.size.height)
        let w = figure.size.width * ratio
        let h = figure.size.height * ratio
        drawFigure(figure, box: CGRect(x: margin + (content - w) / 2, y: height - y - h, width: w, height: h))
        y += h + 4 * scale
        label(item.text!, size: 11.3, leading: 14.5, color: muted, gap: 8, center: true)
    }

    func pair(_ first: Block, _ second: Block) {
        let pair = [first, second]
        let gap: CGFloat = 18
        let column = (content - gap) / 2
        let maxHeight: CGFloat = width > height ? 300 : 125
        let metrics = pair.map { item -> (Figure, CGFloat, CGFloat) in
            let figure = loadFigure(path: item.path!)
            let ratio = min(column / figure.size.width, maxHeight * scale / figure.size.height)
            return (figure, figure.size.width * ratio, figure.size.height * ratio)
        }
        let rowHeight = metrics.map { $0.2 }.max()!
        for index in 0..<2 {
            let left = margin + CGFloat(index) * (column + gap)
            let (figure, w, h) = metrics[index]
            drawFigure(figure, box: CGRect(x: left + (column - w) / 2, y: height - y - (rowHeight + h) / 2, width: w, height: h))
        }
        y += rowHeight + 5 * scale
        let heights = pair.enumerated().map { index, item in
            draw(formatted(item.text!, size: 11.0 * scale, color: muted),
                 x: margin + CGFloat(index) * (column + gap), top: y, width: column,
                 leading: 14.2 * scale, center: true)
        }
        y += (heights.max() ?? 0) + 10 * scale
    }

    func renderBlocks(_ blocks: [Block]) {
        var index = 0
        while index < blocks.count {
            let block = blocks[index]
            switch block.kind {
            case "heading":
                if page == 1 {
                    label(block.text!, size: block.level == 1 ? 43 : 19, leading: block.level == 1 ? 53 : 27,
                          color: ink, bold: true, gap: 21, center: true)
                } else if block.level == 1 {
                    if index > 0 { y += 13 * scale }
                    label(block.text!, size: 24.2, leading: 31, color: ink, bold: true, gap: 12)
                } else {
                    if index > 0 { y += 5.5 * scale }
                    label(block.text!, size: 16.7, leading: 23, color: teal, bold: true, gap: 7)
                }
            case "caption":
                label(block.text!, size: 11.2, leading: 14.0, color: muted, gap: 5)
            case "body":
                let indent: CGFloat = block.text!.hasPrefix("- ") ? 9 : 0
                let text = indent > 0 ? "• " + String(block.text!.dropFirst(2)) : block.text!
                label(text, size: 13.0, leading: 17.1, color: bodyInk, gap: 5.5, indent: indent)
            case "table":
                table(block.rows!, toc: page == 2)
            case "code":
                code(block.text!, language: block.language ?? "", highlights: block.highlights ?? [])
            case "figure":
                figure(block)
            case "pair":
                pair(blocks[index + 1], blocks[index + 2])
                index += 2
            default:
                fatalError("Unknown block kind " + block.kind)
            }
            index += 1
        }
    }

    func chrome() {
        fill(margin, 46, content, 0.65, rule)
        if page > 1 {
            draw(formatted("TOWER DEFENSE  /  รายงานโครงงาน", size: 9.6, color: teal, bold: true),
                 x: margin, top: 27, width: content, leading: 14)
        }
        fill(margin, height - 43, content, 0.65, rule)
        draw(formatted("โครงงานการเขียนโปรแกรมเชิงวัตถุ", size: 9.3, color: muted),
             x: margin, top: height - 35, width: content - 30, leading: 14)
        draw(formatted(String(page), size: 9.3, color: muted),
             x: width - margin - 16, top: height - 35, width: 16, leading: 14, center: true)
    }
}

let inputs = CommandLine.arguments
let specification = try Data(contentsOf: URL(fileURLWithPath: inputs[1]))
let pages = try JSONDecoder().decode([Page].self, from: specification)
let output = URL(fileURLWithPath: inputs[2])
var defaultBox = CGRect(origin: .zero, size: paper)
let metadata: [String: Any] = [kCGPDFContextTitle as String: "Tower Defense — รายงานโครงงาน",
                               kCGPDFContextSubject as String: "Undergraduate Object-Oriented Programming",
                               kCGPDFContextCreator as String: "Tower Defense project documentation"]
var layouts: [(size: CGSize, shots: Int, density: CGFloat)] = []
var hasOverflow = false
for (offset, page) in pages.enumerated() {
    let number = offset + 1
    let size = page.landscape ? CGSize(width: paper.height, height: paper.width) : paper
    let shots = page.blocks.filter { $0.path?.contains("/screenshots/") == true }.count
    var selected: CGFloat = 1
    var measured: CGFloat = 0
    var fits = false
    while selected >= 0.849 {
        let probe = Layout(page: number, size: size, scale: selected, context: nil, shotCount: shots)
        probe.renderBlocks(page.blocks)
        measured = probe.y
        if measured <= size.height - probe.bottom {
            fits = true
            break
        }
        selected -= 0.025
    }
    if !fits {
        fputs("Page \(number) ends at \(Int(measured)) with \(Int(size.height - 53)) available\n", stderr)
        hasOverflow = true
    }
    print("Page \(number): scale \(String(format: "%.3f", selected)), content bottom \(Int(measured))")
    layouts.append((size, shots, selected))
}
if hasOverflow { exit(1) }
guard let context = CGContext(output as CFURL, mediaBox: &defaultBox, metadata as CFDictionary) else {
    fatalError("Cannot create PDF")
}
for (offset, page) in pages.enumerated() {
    let number = offset + 1
    let (size, shots, density) = layouts[offset]
    var box = CGRect(origin: .zero, size: size)
    let data = Data(bytes: &box, count: MemoryLayout<CGRect>.size)
    context.beginPDFPage([kCGPDFContextMediaBox as String: data] as CFDictionary)
    context.addDestination("p\(number)" as CFString, at: CGPoint(x: 47, y: size.height - 50))
    let layout = Layout(page: number, size: size, scale: density, context: context, shotCount: shots)
    layout.chrome()
    layout.renderBlocks(page.blocks)
    context.endPDFPage()
}
context.closePDF()
