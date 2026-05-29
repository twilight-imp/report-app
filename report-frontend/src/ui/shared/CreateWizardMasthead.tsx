export type WizardStep = 1 | 2 | 3;

type CreateWizardMastheadProps = {
  step: WizardStep;
  complete?: boolean;
};

export function CreateWizardMasthead({ step, complete = false }: CreateWizardMastheadProps) {
  const effectiveStep = complete ? 3 : step;

  return (
    <div className="wizard-timeline" data-step={effectiveStep} data-complete={complete ? "true" : "false"}>
      <div className="wizard-timeline__track">
        <div className="wizard-timeline__rail" aria-hidden="true">
          <div className="wizard-timeline__fill" />
        </div>
        <ol className="wizard-timeline__nodes">
          <li className="wizard-timeline__node" data-node="1">
            <span className="wizard-timeline__badge" aria-hidden="true">
              1
            </span>
            <span className="wizard-timeline__label">Параметры</span>
          </li>
          <li className="wizard-timeline__node" data-node="2">
            <span className="wizard-timeline__badge" aria-hidden="true">
              2
            </span>
            <span className="wizard-timeline__label">Данные</span>
          </li>
          <li className="wizard-timeline__node" data-node="3">
            <span className="wizard-timeline__badge" aria-hidden="true">
              3
            </span>
            <span className="wizard-timeline__label">Запуск</span>
          </li>
        </ol>
      </div>
    </div>
  );
}
