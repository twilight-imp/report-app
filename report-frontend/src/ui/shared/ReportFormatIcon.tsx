import { File, FileText } from "lucide-react";
import type { ReportOutputFormat } from "../../model";

export function ReportFormatIcon({ format }: { format: ReportOutputFormat }) {
  if (format === "DOCX") {
    return <FileText size={18} className="report-format-icon report-format-icon--docx" aria-hidden />;
  }
  return <File size={18} className="report-format-icon report-format-icon--pdf" aria-hidden />;
}
