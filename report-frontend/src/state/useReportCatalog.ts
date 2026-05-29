import { useCallback, useState } from "react";
import { fetchChartTemplates, fetchDatasets } from "../infrastructure/api";
import type { ChartTemplate, Dataset } from "../model";

export function useReportCatalog(setError: (message: string | null) => void) {
  const [datasets, setDatasets] = useState<Dataset[]>([]);
  const [chartTemplates, setChartTemplates] = useState<ChartTemplate[]>([]);

  const loadCatalog = useCallback(async () => {
    try {
      const [datasetItems, chartTemplateItems] = await Promise.all([
        fetchDatasets(),
        fetchChartTemplates("all")
      ]);
      setDatasets(datasetItems);
      setChartTemplates(chartTemplateItems);
      return { datasetItems, chartTemplateItems };
    } catch (catalogError) {
      setError((catalogError as Error).message);
      return null;
    }
  }, [setError]);

  return {
    datasets,
    setDatasets,
    chartTemplates,
    setChartTemplates,
    loadCatalog
  };
}
