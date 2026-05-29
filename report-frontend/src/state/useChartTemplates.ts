import { FormEvent, useCallback, useEffect, useMemo, useState } from "react";
import {
  archiveChartTemplate,
  createChartTemplate,
  fetchChartTemplates,
  fetchDatasetFields,
  restoreChartTemplate,
  updateChartTemplate
} from "../infrastructure/api";
import { chartTypeSupportsMultiY, joinYFields, parseYFields } from "../lib/chartTemplateForm";
import type { ChartTemplate, Dataset, DatasetField } from "../model";

export type ChartTemplatesContext = {
  datasets: Dataset[];
  chartTemplates: ChartTemplate[];
  setChartTemplates: React.Dispatch<React.SetStateAction<ChartTemplate[]>>;
  selectedDatasetIds: string[];
  setSelectedDatasetIds: React.Dispatch<React.SetStateAction<string[]>>;
  selectedChartTemplateIds: string[];
  setSelectedChartTemplateIds: React.Dispatch<React.SetStateAction<string[]>>;
  setError: (message: string | null) => void;
  setWizardError: (message: string | null) => void;
  setLoading: (value: boolean) => void;
};

export function useChartTemplates(ctx: ChartTemplatesContext) {
  const {
    datasets,
    chartTemplates,
    setChartTemplates,
    selectedDatasetIds,
    setSelectedDatasetIds,
    selectedChartTemplateIds,
    setSelectedChartTemplateIds,
    setError,
    setWizardError,
    setLoading
  } = ctx;

  const [chartScope, setChartScope] = useState<"active" | "archived">("active");
  const [newTemplateDatasetId, setNewTemplateDatasetId] = useState("");
  const [newTemplateName, setNewTemplateName] = useState("");
  const [newTemplateChartType, setNewTemplateChartType] = useState("LINE");
  const [newTemplateMode, setNewTemplateMode] = useState<"AGGREGATED" | "RAW" | "COUNT_ONLY">("AGGREGATED");
  const [newTemplateAggregation, setNewTemplateAggregation] = useState("SUM");
  const [newTemplateXField, setNewTemplateXField] = useState("");
  const [newTemplateYField, setNewTemplateYField] = useState("");
  const [newTemplateYFields, setNewTemplateYFields] = useState<string[]>([]);
  const [newTemplateFields, setNewTemplateFields] = useState<DatasetField[]>([]);
  const [templateModalOpen, setTemplateModalOpen] = useState(false);
  const [editingTemplateId, setEditingTemplateId] = useState<string | null>(null);
  const [templateFormError, setTemplateFormError] = useState<string | null>(null);

  const visibleChartTemplates = useMemo(
    () =>
      chartTemplates.filter((template) =>
        chartScope === "archived" ? !template.active : template.active
      ),
    [chartTemplates, chartScope]
  );

  const templatesByDataset = useMemo(
    () =>
      visibleChartTemplates.reduce<Record<string, ChartTemplate[]>>((acc, template) => {
        acc[template.datasetId] = acc[template.datasetId]
          ? [...acc[template.datasetId], template]
          : [template];
        return acc;
      }, {}),
    [visibleChartTemplates]
  );

  const selectedYFieldMeta = newTemplateFields.find((field) => field.name === newTemplateYField);
  const selectedXFieldMeta = newTemplateFields.find((field) => field.name === newTemplateXField);
  const supportsMultiY = chartTypeSupportsMultiY(newTemplateChartType);
  const modeHint =
    newTemplateMode === "COUNT_ONLY"
      ? "COUNT_ONLY: считает количество строк по X."
      : newTemplateMode === "RAW"
        ? "RAW: исходные значения без агрегации."
        : "AGGREGATED: агрегирует Y по X (SUM/AVG/MIN/MAX).";

  useEffect(() => {
    if (!newTemplateDatasetId) {
      setNewTemplateFields([]);
      return;
    }
    if (editingTemplateId) {
      return;
    }
    void loadDatasetFields(newTemplateDatasetId);
  }, [newTemplateDatasetId, editingTemplateId]);

  async function loadDatasetFields(datasetId: string) {
    try {
      const fields = await fetchDatasetFields(datasetId);
      setNewTemplateFields(fields);

      const dateField = fields.find((field) => field.dateLike);
      const numericField = fields.find((field) => field.numeric && field.name !== dateField?.name);
      const fallbackX = dateField?.name ?? fields[0]?.name ?? "";
      const fallbackY = numericField?.name ?? fields.find((field) => field.name !== fallbackX)?.name ?? "";

      setNewTemplateXField((prev) => (prev && fields.some((field) => field.name === prev) ? prev : fallbackX));
      setNewTemplateYField((prev) => (prev && fields.some((field) => field.name === prev) ? prev : fallbackY));
      setNewTemplateYFields((prev) => {
        const filtered = prev.filter((name) => fields.some((field) => field.name === name));
        if (filtered.length > 0) {
          return filtered;
        }
        return fallbackY ? [fallbackY] : [];
      });
    } catch (fieldsError) {
      setError((fieldsError as Error).message);
    }
  }

  function toggleSelection(items: string[], id: string, setter: (next: string[]) => void) {
    setter(items.includes(id) ? items.filter((item) => item !== id) : [...items, id]);
  }

  function toggleChartTemplate(templateId: string) {
    toggleSelection(selectedChartTemplateIds, templateId, setSelectedChartTemplateIds);
  }

  function applyTemplateToForm(template: ChartTemplate) {
    setNewTemplateName(template.name);
    setNewTemplateChartType(template.chartType);
    setNewTemplateXField(template.xField ?? "");
    const rawAgg = (template.aggregation ?? "SUM").toUpperCase();
    if (rawAgg === "RAW") {
      setNewTemplateMode("RAW");
      setNewTemplateAggregation("SUM");
    } else if (rawAgg === "COUNT_ONLY") {
      setNewTemplateMode("COUNT_ONLY");
      setNewTemplateAggregation("COUNT");
    } else {
      setNewTemplateMode("AGGREGATED");
      setNewTemplateAggregation(rawAgg);
    }
    const yStr = template.yField ?? "";
    const parts = parseYFields(yStr);
    if (chartTypeSupportsMultiY(template.chartType) && parts.length > 1) {
      setNewTemplateYFields(parts.slice(0, 3));
      setNewTemplateYField("");
    } else {
      setNewTemplateYField(yStr);
      setNewTemplateYFields([]);
    }
  }

  function replaceChartTemplateInList(items: ChartTemplate[], updated: ChartTemplate): ChartTemplate[] {
    const updatedId = updated.id.toLowerCase();
    let replaced = false;
    const next = items.map((item) => {
      if (item.id.toLowerCase() === updatedId) {
        replaced = true;
        return updated;
      }
      return item;
    });
    return replaced ? next : [...next, updated];
  }

  const closeTemplateModal = useCallback(() => {
    setTemplateModalOpen(false);
    setEditingTemplateId(null);
    setTemplateFormError(null);
    setNewTemplateDatasetId("");
    setNewTemplateName("");
    setNewTemplateChartType("LINE");
    setNewTemplateMode("AGGREGATED");
    setNewTemplateAggregation("SUM");
    setNewTemplateXField("");
    setNewTemplateYField("");
    setNewTemplateYFields([]);
  }, []);

  function toggleDatasetSelection(datasetId: string) {
    const isSelected = selectedDatasetIds.includes(datasetId);
    if (isSelected) {
      setSelectedDatasetIds((prev) => prev.filter((id) => id !== datasetId));
      const templateIds = (templatesByDataset[datasetId] ?? []).map((item) => item.id);
      setSelectedChartTemplateIds((prev) => prev.filter((id) => !templateIds.includes(id)));
      if (templateModalOpen && newTemplateDatasetId === datasetId) {
        closeTemplateModal();
      }
      return;
    }
    setSelectedDatasetIds((prev) => [...prev, datasetId]);
    const templateIds = (templatesByDataset[datasetId] ?? []).map((item) => item.id);
    setSelectedChartTemplateIds((prev) => [...new Set([...prev, ...templateIds])]);
  }

  function openTemplateForm(datasetId: string) {
    setError(null);
    setTemplateFormError(null);
    setEditingTemplateId(null);
    setNewTemplateName("");
    setNewTemplateChartType("LINE");
    setNewTemplateMode("AGGREGATED");
    setNewTemplateAggregation("SUM");
    setNewTemplateXField("");
    setNewTemplateYField("");
    setNewTemplateYFields([]);
    setNewTemplateDatasetId(datasetId);
    setTemplateModalOpen(true);
  }

  async function openEditTemplate(template: ChartTemplate) {
    setError(null);
    setTemplateFormError(null);
    setEditingTemplateId(template.id);
    setNewTemplateDatasetId(template.datasetId);
    applyTemplateToForm(template);
    setTemplateModalOpen(true);
    try {
      const fields = await fetchDatasetFields(template.datasetId);
      setNewTemplateFields(fields);
    } catch (fieldsError) {
      setTemplateFormError((fieldsError as Error).message);
    }
  }

  async function archiveTemplate(templateId: string) {
    setLoading(true);
    setError(null);
    try {
      const updated = await archiveChartTemplate(templateId);
      setChartTemplates((prev) => prev.map((item) => (item.id === templateId ? updated : item)));
      setSelectedChartTemplateIds((prev) => prev.filter((id) => id !== templateId));
    } catch (archiveError) {
      setError((archiveError as Error).message);
    } finally {
      setLoading(false);
    }
  }

  async function restoreTemplate(templateId: string) {
    setLoading(true);
    setError(null);
    try {
      const updated = await restoreChartTemplate(templateId);
      setChartTemplates((prev) => prev.map((item) => (item.id === templateId ? updated : item)));
    } catch (restoreError) {
      setError((restoreError as Error).message);
    } finally {
      setLoading(false);
    }
  }

  function handleModeChange(nextMode: "AGGREGATED" | "RAW" | "COUNT_ONLY") {
    setNewTemplateMode(nextMode);
    if (nextMode === "AGGREGATED" && !newTemplateAggregation) {
      setNewTemplateAggregation("SUM");
    }
    if (nextMode === "COUNT_ONLY") {
      setNewTemplateAggregation("COUNT");
    }
  }

  function handleYFieldChange(nextYField: string) {
    setNewTemplateYField(nextYField);
    const yMeta = newTemplateFields.find((field) => field.name === nextYField);
    if (newTemplateMode === "COUNT_ONLY" && yMeta?.numeric) {
      setNewTemplateMode("AGGREGATED");
      setNewTemplateAggregation("SUM");
    }
  }

  function toggleYField(fieldName: string) {
    setNewTemplateYFields((prev) =>
      prev.includes(fieldName) ? prev.filter((item) => item !== fieldName) : [...prev, fieldName].slice(0, 3)
    );
  }

  async function submitNewTemplate(event: FormEvent) {
    event.preventDefault();
    setTemplateFormError(null);
    if (!newTemplateDatasetId || !newTemplateName.trim() || !newTemplateXField.trim()) {
      setTemplateFormError("Заполните название и поле X");
      return;
    }
    const yFieldCombined =
      supportsMultiY && newTemplateYFields.length > 0 ? joinYFields(newTemplateYFields) : newTemplateYField;

    if (newTemplateMode !== "COUNT_ONLY" && !yFieldCombined.trim()) {
      setTemplateFormError("Выберите поле Y");
      return;
    }

    const modeToSend = newTemplateMode;
    const aggregationToSend = newTemplateMode === "AGGREGATED" ? newTemplateAggregation : undefined;

    setLoading(true);
    try {
      if (editingTemplateId) {
        await updateChartTemplate(editingTemplateId, {
          name: newTemplateName.trim(),
          chartType: newTemplateChartType,
          xField: newTemplateXField,
          yField: modeToSend === "COUNT_ONLY" ? undefined : yFieldCombined || undefined,
          aggregationMode: modeToSend,
          aggregation: aggregationToSend
        });
        setChartTemplates(await fetchChartTemplates("all"));
        closeTemplateModal();
        return;
      }

      const created = await createChartTemplate({
        datasetId: newTemplateDatasetId,
        name: newTemplateName,
        chartType: newTemplateChartType,
        xField: newTemplateXField,
        yField: modeToSend === "COUNT_ONLY" ? undefined : yFieldCombined,
        aggregationMode: modeToSend,
        aggregation: aggregationToSend
      });
      setChartTemplates((prev) => replaceChartTemplateInList(prev, created));
      setSelectedChartTemplateIds((prev) => (prev.includes(created.id) ? prev : [...prev, created.id]));
      setSelectedDatasetIds((prev) => (prev.includes(created.datasetId) ? prev : [...prev, created.datasetId]));
      closeTemplateModal();
    } catch (templateError) {
      setTemplateFormError((templateError as Error).message);
    } finally {
      setLoading(false);
    }
  }

  const chartsBlock = {
    scope: chartScope,
    setScope: setChartScope,
    datasets,
    templatesByDataset,
    selectedDatasetIds,
    selectedChartTemplateIds,
    toggleDataset: toggleDatasetSelection,
    openTemplateForm,
    toggleChartTemplate,
    openEditTemplate,
    archiveTemplate,
    restoreTemplate
  };

  const templateModalBlock = {
    open: templateModalOpen,
    editingId: editingTemplateId,
    datasetId: newTemplateDatasetId,
    formError: templateFormError
  };

  const newTemplateBlock = {
    fields: newTemplateFields,
    name: newTemplateName,
    chartType: newTemplateChartType,
    mode: newTemplateMode,
    xField: newTemplateXField,
    yField: newTemplateYField,
    yFields: newTemplateYFields,
    aggregation: newTemplateAggregation,
    modeHint,
    supportsMultiY,
    selectedYFieldMeta,
    selectedXFieldMeta,
    setName: setNewTemplateName,
    setChartType: setNewTemplateChartType,
    setMode: handleModeChange,
    setXField: setNewTemplateXField,
    setYField: handleYFieldChange,
    toggleYField,
    setAggregation: setNewTemplateAggregation,
    submit: submitNewTemplate
  };

  return {
    chartsBlock,
    templateModalBlock,
    newTemplateBlock,
    closeTemplateModal,
    initDefaultSelection: (datasetItems: Dataset[], chartTemplateItems: ChartTemplate[]) => {
      if (datasetItems.length > 0) {
        setSelectedDatasetIds(datasetItems.map((item) => item.id));
        setNewTemplateDatasetId(datasetItems[0].id);
      }
      if (chartTemplateItems.length > 0) {
        setSelectedChartTemplateIds(chartTemplateItems.map((item) => item.id));
      }
    }
  };
}
