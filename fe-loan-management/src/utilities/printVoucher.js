import { ElMessageBox } from "element-plus";
import { options } from "../mixins/alertOption";
import bahlLogo from "../assets/bahl-logo.png";

function escapePdfText(value) {
  return String(value ?? "")
    .replace(/[^\x20-\x7E—]/g, "?")
    .replace(/\\/g, "\\\\")
    .replace(/\(/g, "\\(")
    .replace(/\)/g, "\\)")
    .replace(/—/g, "\\227");
}

function encodePdfText(text) {
  return new TextEncoder().encode(text);
}

function concatenateBytes(parts) {
  const length = parts.reduce((total, part) => total + part.length, 0);
  const result = new Uint8Array(length);
  let offset = 0;
  for (const part of parts) {
    result.set(part, offset);
    offset += part.length;
  }
  return result;
}

async function loadLogoJpeg() {
  const image = new Image();
  await new Promise((resolve, reject) => {
    image.onload = resolve;
    image.onerror = () => reject(new Error("Unable to load the Bank AL Habib logo."));
    image.src = bahlLogo;
  });

  const canvas = document.createElement("canvas");
  canvas.width = 400;
  canvas.height = Math.round((image.height / image.width) * canvas.width);
  const context = canvas.getContext("2d");
  if (!context) throw new Error("Unable to prepare the Bank AL Habib logo.");

  context.fillStyle = "#fff";
  context.fillRect(0, 0, canvas.width, canvas.height);
  context.drawImage(image, 0, 0, canvas.width, canvas.height);

  const base64 = canvas.toDataURL("image/jpeg", 0.9).split(",")[1];
  const binary = window.atob(base64);
  const jpegBytes = new Uint8Array(binary.length);
  for (let index = 0; index < binary.length; index += 1) {
    jpegBytes[index] = binary.charCodeAt(index);
  }
  return jpegBytes;
}

function drawPdfText(
  commands,
  text,
  x,
  y,
  { size = 9, font = "F1", align = "left" } = {}
) {
  const safeText = escapePdfText(text);
  const textWidth = String(text ?? "").length * size * 0.5;
  const textX = align === "center" ? x - textWidth / 2 : x;
  commands.push(
    `BT /${font} ${size} Tf 0 g ${textX.toFixed(2)} ${y.toFixed(2)} Td (${safeText}) Tj ET`
  );
}

async function createVoucherPdf(printData, loanReference = {}) {
  const rows = Array.isArray(printData) ? printData : [];
  const logoBytes = await loadLogoJpeg();
  const commands = [];
  const loanNo = loanReference.loanNo || "";
  const loanYear = loanReference.loanYear || "";
  drawPdfText(commands, "LOAN VOUCHER", 421, 566, {
    size: 16,
    font: "F2",
    align: "center",
  });
  drawPdfText(
    commands,
    `AUTHORIZED LOAN — ${loanNo}/${loanYear}`,
    421,
    542,
    { size: 11, font: "F2", align: "center" }
  );
  const columns = [
    { key: "transaction_code", width: 92, title: ["Transaction", "Code"] },
    { key: "voucher_no", width: 80, title: ["Voucher", "No."] },
    { key: "transaction_no", width: 92, title: ["Transaction", "No."] },
    { key: "account_no", width: 112, title: ["Account", "No."] },
    { key: "account_title", width: 96, title: ["Account", "Title"] },
    { key: "currency", width: 80, title: ["Currency"] },
    { key: "debit_amount", width: 123, title: ["Debit", "Amount"] },
    { key: "credit_amount", width: 123, title: ["Credit", "Amount"] },
  ];
  const tableX = 22;
  const tableWidth = columns.reduce((total, column) => total + column.width, 0);
  const tableTop = 515;
  const headerHeight = 34;
  const rowHeight = 35;
  const dataTop = tableTop - headerHeight;
  const displayedRows = rows.slice(0, 8);
  const tableBottom = dataTop - rowHeight * displayedRows.length;

  commands.push(
    `1 1 0 rg ${tableX} ${dataTop} ${tableWidth} ${headerHeight} re f`,
    "0 G 0.7 w"
  );

  const columnEdges = [tableX];
  columns.forEach((column) => {
    columnEdges.push(columnEdges[columnEdges.length - 1] + column.width);
  });
  const horizontalEdges = [
    tableTop,
    dataTop,
    ...displayedRows.map((_, index) => dataTop - rowHeight * (index + 1)),
  ];

  horizontalEdges.forEach((y) => {
    commands.push(`${tableX} ${y} m ${tableX + tableWidth} ${y} l S`);
  });
  columnEdges.forEach((x) => {
    commands.push(`${x} ${tableTop} m ${x} ${tableBottom} l S`);
  });

  columns.forEach((column, index) => {
    const x = columnEdges[index];
    column.title.forEach((line, lineIndex) => {
      drawPdfText(commands, line, x + 5, tableTop - 14 - lineIndex * 12, {
        size: 9,
        font: "F2",
      });
    });
  });

  displayedRows.forEach((row, rowIndex) => {
    const rowTop = dataTop - rowHeight * rowIndex;
    columns.forEach((column, columnIndex) => {
      const value = String(row[column.key] ?? "");
      const x = columnEdges[columnIndex];
      if (["transaction_code", "transaction_no"].includes(column.key)) {
        drawPdfText(commands, value, x + column.width / 2, rowTop - 24, {
          size: 9,
          align: "center",
        });
      } else if (column.key === "voucher_no" && value.includes("/")) {
        const [voucherNo, voucherYear] = value.split("/");
        drawPdfText(commands, `${voucherNo.trim()} /`, x + 5, rowTop - 15);
        drawPdfText(commands, voucherYear.trim(), x + 5, rowTop - 29);
      } else if (column.key === "account_no") {
        const accountLines = value.match(/.{1,10}/g) || [value];
        accountLines.slice(0, 2).forEach((line, index) => {
          drawPdfText(commands, line, x + 5, rowTop - 15 - index * 14, {
            size: 7,
          });
        });
      } else if (column.key === "account_title" && value.includes(" ")) {
        const words = value.split(/\s+/);
        const titleLines =
          words.length > 2
            ? [words.slice(0, words.length - 1).join(" "), words[words.length - 1]]
            : words;
        titleLines.forEach((line, index) => {
          drawPdfText(commands, line, x + 5, rowTop - 15 - index * 14);
        });
      } else {
        drawPdfText(commands, value, x + 5, rowTop - 24);
      }
    });
  });

  drawPdfText(commands, "Bank AL Habib", 784, 40, {
    size: 10,
    font: "F2",
    align: "center",
  });
  commands.push("q 72 0 0 66 748 58 cm /Logo Do Q");

  const contentBytes = encodePdfText(commands.join("\n"));
  const logoHeight = Math.round((769 / 834) * 400);
  const imageObject = concatenateBytes([
    encodePdfText(
      `<< /Type /XObject /Subtype /Image /Width 400 /Height ${logoHeight} /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length ${logoBytes.length} >>\nstream\n`
    ),
    logoBytes,
    encodePdfText("\nendstream"),
  ]);
  const objects = [
    encodePdfText("<< /Type /Catalog /Pages 2 0 R >>"),
    encodePdfText("<< /Type /Pages /Kids [3 0 R] /Count 1 >>"),
    encodePdfText(
      "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 842 595] /Resources << /Font << /F1 4 0 R /F2 5 0 R >> /XObject << /Logo 7 0 R >> >> /Contents 6 0 R >>"
    ),
    encodePdfText(
      "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>"
    ),
    encodePdfText(
      "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>"
    ),
    concatenateBytes([
      encodePdfText(`<< /Length ${contentBytes.length} >>\nstream\n`),
      contentBytes,
      encodePdfText("\nendstream"),
    ]),
    imageObject,
  ];

  const pdfParts = [encodePdfText("%PDF-1.4\n")];
  const offsets = [0];
  let byteLength = pdfParts[0].length;
  objects.forEach((object, index) => {
    const objectStart = encodePdfText(`${index + 1} 0 obj\n`);
    const objectEnd = encodePdfText("\nendobj\n");
    offsets.push(byteLength);
    pdfParts.push(objectStart, object, objectEnd);
    byteLength += objectStart.length + object.length + objectEnd.length;
  });

  const xrefOffset = byteLength;
  let xref = `xref\n0 ${objects.length + 1}\n0000000000 65535 f \n`;
  offsets.slice(1).forEach((offset) => {
    xref += `${String(offset).padStart(10, "0")} 00000 n \n`;
  });
  xref += `trailer\n<< /Size ${objects.length + 1} /Root 1 0 R >>\n`;
  xref += `startxref\n${xrefOffset}\n%%EOF\n`;
  pdfParts.push(encodePdfText(xref));

  return concatenateBytes(pdfParts);
}

export const printPDF = async (printData, loanReference) => {
  try {
    const bytes = await createVoucherPdf(printData, loanReference);
    const fileUrl = window.URL.createObjectURL(
      new Blob([bytes], { type: "application/pdf" })
    );
    const link = document.createElement("a");
    link.href = fileUrl;
    link.setAttribute("download", "Voucher.pdf");
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    window.setTimeout(() => window.URL.revokeObjectURL(fileUrl), 1000);
  } catch (error) {
    console.error(error);
    await ElMessageBox.alert(error.message, "Message", options);
  }
};
