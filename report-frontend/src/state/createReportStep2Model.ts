import type { FormEvent } from "react";
import type { ChartTemplate, Dataset, DatasetField } from "../model";

export type CreateReportStep2Model = {
  loading: boolean;
  charts: {
    scope: "active" | "archived";
    setScope: (scope: "active" | "archived") => void;
    datasets: Dataset[];
    templatesByDataset: Record<string, ChartTemplate[]>;
    selectedDatasetIds: string[];
    selectedChartTemplateIds: string[];
    toggleDataset: (datasetId: string) => void;
    openTemplateForm: (datasetId: string) => void;
    toggleChartTemplate: (templateId: string) => void;
    openEditTemplate: (template: ChartTemplate) => void;
    archiveTemplate: (templateId: string) => void;
    restoreTemplate: (templateId: string) => void;
  };
  templateModal: {
    open: boolean;
    editingId: string | null;
    datasetId: string;
    formError: string | null;
  };
  closeTemplateModal: () => void;
  newTemplate: {
    fields: DatasetField[];
    name: string;
    chartType: string;
    mode: "AGGREGATED" | "RAW" | "COUNT_ONLY";
    xField: string;
    yField: string;
    yFields: string[];
    aggregation: string;
    modeHint: string;
    supportsMultiY: boolean;
    selectedYFieldMeta: DatasetField | undefined;
    selectedXFieldMeta: DatasetField | undefined;
    setName: (value: string) => void;
    setChartType: (value: string) => void;
    setMode: (mode: "AGGREGATED" | "RAW" | "COUNT_ONLY") => void;
    setXField: (value: string) => void;
    setYField: (value: string) => void;
    toggleYField: (fieldName: string) => void;
    setAggregation: (value: string) => void;
    submit: (event: FormEvent) => void;
  };
  wizardError: string | null;
  backToStep1: () => void;
  moveToStep3: () => void;
};
