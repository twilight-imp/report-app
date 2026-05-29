import type { CreateReportStep2Model } from "../../state/createReportStep2Model";

type NewTemplateModel = CreateReportStep2Model["newTemplate"];

const CHART_TYPE_LABELS: Record<string, string> = {
  LINE: "Линейная",
  BAR: "Столбчатая (групп.)",
  STACKED_BAR: "Столбчатая (стек)",
  AREA: "Область",
  DONUT: "Кольцевая"
};

export function ChartTemplateFormFields({ newTemplate }: { newTemplate: NewTemplateModel }) {
  return (
    <>
      <label>
        Название
        <input
          value={newTemplate.name}
          onChange={(event) => newTemplate.setName(event.target.value)}
          placeholder="Например, Динамика по месяцам"
        />
      </label>
      <label>
        Тип диаграммы
        <select value={newTemplate.chartType} onChange={(event) => newTemplate.setChartType(event.target.value)}>
          {Object.entries(CHART_TYPE_LABELS).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </select>
      </label>
      <label>
        Режим расчета
        <select
          value={newTemplate.mode}
          onChange={(event) => newTemplate.setMode(event.target.value as "AGGREGATED" | "RAW" | "COUNT_ONLY")}
        >
          <option value="AGGREGATED">AGGREGATED</option>
          <option value="RAW">RAW</option>
          <option value="COUNT_ONLY">COUNT_ONLY</option>
        </select>
        <small>{newTemplate.modeHint}</small>
      </label>
      <label>
        Значение X
        <select value={newTemplate.xField} onChange={(event) => newTemplate.setXField(event.target.value)}>
          {newTemplate.fields.map((field) => (
            <option key={field.name} value={field.name}>
              {field.name} ({field.dataType})
            </option>
          ))}
        </select>
      </label>
      <label>
        Значение Y
        {newTemplate.supportsMultiY ? (
          <div className="multi-picker">
            {newTemplate.fields
              .filter((field) => field.numeric || field.dateLike)
              .map((field) => (
                <label key={field.name} className="checkbox-row">
                  <input
                    type="checkbox"
                    checked={newTemplate.yFields.includes(field.name)}
                    onChange={() => newTemplate.toggleYField(field.name)}
                    disabled={
                      (newTemplate.mode === "COUNT_ONLY") ||
                      (!newTemplate.yFields.includes(field.name) && newTemplate.yFields.length >= 3)
                    }
                  />
                  {field.name} ({field.dataType})
                </label>
              ))}
          </div>
        ) : (
          <select
            value={newTemplate.yField}
            onChange={(event) => newTemplate.setYField(event.target.value)}
            disabled={newTemplate.mode === "COUNT_ONLY"}
          >
            {newTemplate.fields.map((field) => (
              <option key={field.name} value={field.name}>
                {field.name} ({field.dataType})
              </option>
            ))}
          </select>
        )}
        <small>
          {newTemplate.mode === "COUNT_ONLY"
            ? "В COUNT_ONLY поле Y не используется."
            : newTemplate.supportsMultiY
              ? "Можно выбрать до 3 показателей Y (в т.ч. в режиме RAW — на графике будет несколько линий)."
              : newTemplate.selectedYFieldMeta?.numeric
                ? "Y числовой: подходит для SUM/AVG."
                : "Для AGGREGATED лучше выбирать числовое поле Y."}
        </small>
      </label>
      <label>
        Агрегация
        <select
          value={newTemplate.aggregation}
          onChange={(event) => newTemplate.setAggregation(event.target.value)}
          disabled={newTemplate.mode !== "AGGREGATED"}
        >
          <option value="SUM">SUM</option>
          <option value="AVG">AVG</option>
          <option value="MIN">MIN</option>
          <option value="MAX">MAX</option>
          <option value="COUNT">COUNT</option>
        </select>
        <small>
          {newTemplate.selectedXFieldMeta?.dateLike
            ? "Для помесячных графиков обычно SUM."
            : "Если X не дата, агрегация считается по категориям X."}
        </small>
      </label>
    </>
  );
}
