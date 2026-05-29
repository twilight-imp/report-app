export type ChartTemplate = {
  id: string;
  datasetId: string;
  name: string;
  chartType: string;
  xField: string;
  yField: string;
  aggregation: string;
  active: boolean;
};

export type CreateChartTemplatePayload = {
  datasetId: string;
  name: string;
  chartType: string;
  xField: string;
  yField?: string;
  aggregationMode: "AGGREGATED" | "RAW" | "COUNT_ONLY";
  aggregation?: string;
};

export type UpdateChartTemplatePayload = {
  name?: string;
  chartType?: string;
  xField?: string;
  yField?: string;
  aggregationMode?: "AGGREGATED" | "RAW" | "COUNT_ONLY";
  aggregation?: string;
};
