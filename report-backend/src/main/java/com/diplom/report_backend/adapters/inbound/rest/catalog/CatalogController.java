package com.diplom.report_backend.adapters.inbound.rest.catalog;

import com.diplom.report_backend.application.catalog.CatalogApplicationService;
import com.diplom.report_backend.application.catalog.dto.ChartTemplateItem;
import com.diplom.report_backend.application.catalog.dto.CreateChartTemplateCommand;
import com.diplom.report_backend.application.catalog.dto.DatasetFieldItem;
import com.diplom.report_backend.application.catalog.dto.DatasetListItem;
import com.diplom.report_backend.application.catalog.dto.UpdateChartTemplateCommand;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {

    private final CatalogApplicationService catalogApplicationService;

    public CatalogController(CatalogApplicationService catalogApplicationService) {
        this.catalogApplicationService = catalogApplicationService;
    }

    @GetMapping("/datasets")
    public List<DatasetListItem> datasets() {
        return catalogApplicationService.listDatasets();
    }

    @GetMapping("/chart-templates")
    public List<ChartTemplateItem> chartTemplates(@RequestParam(defaultValue = "active") String scope) {
        return catalogApplicationService.listChartTemplates(scope);
    }

    @GetMapping("/datasets/{datasetId}/fields")
    public List<DatasetFieldItem> datasetFields(@PathVariable UUID datasetId) {
        return catalogApplicationService.datasetFields(datasetId);
    }

    @PostMapping("/chart-templates")
    @ResponseStatus(HttpStatus.CREATED)
    public ChartTemplateItem createChartTemplate(@Valid @RequestBody CreateChartTemplateCommand request) {
        return catalogApplicationService.createChartTemplate(request);
    }

    @PatchMapping("/chart-templates/{id}")
    public ChartTemplateItem updateChartTemplate(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateChartTemplateCommand request
    ) {
        return catalogApplicationService.updateChartTemplate(id, request);
    }

    @PostMapping("/chart-templates/{id}/archive")
    public ChartTemplateItem archiveChartTemplate(@PathVariable UUID id) {
        return catalogApplicationService.archiveChartTemplate(id);
    }

    @PostMapping("/chart-templates/{id}/restore")
    public ChartTemplateItem restoreChartTemplate(@PathVariable UUID id) {
        return catalogApplicationService.restoreChartTemplate(id);
    }
}
