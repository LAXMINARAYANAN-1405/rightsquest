import BasePage from './BasePage';

export class LearnPage extends BasePage {
    // Search & Filter
    public get searchInput() { return $('~input_search_modules'); }
    public get filterChipAll() { return $('~chip_filter_all'); }
    public get filterChipLabor() { return $('~chip_filter_labor'); }
    public get filterChipConsumer() { return $('~chip_filter_consumer'); }
    public get filterChipTenant() { return $('~chip_filter_tenant'); }

    // Module Items
    public get moduleCardFirst() { return $('~card_module_0'); }
    public get moduleTitleText() { return $('~text_module_title'); }
    public get moduleProgressBar() { return $('~progress_module'); }
    public get startModuleButton() { return $('~btn_start_module'); }

    // Actions
    public async searchModule(query: string) {
        await this.searchInput.setValue(query);
        await this.hideKeyboardIfShown();
    }

    public async selectFilter(category: 'all' | 'labor' | 'consumer' | 'tenant') {
        if (category === 'all') await this.filterChipAll.click();
        if (category === 'labor') await this.filterChipLabor.click();
        if (category === 'consumer') await this.filterChipConsumer.click();
        if (category === 'tenant') await this.filterChipTenant.click();
    }

    public async openFirstModule() {
        await this.moduleCardFirst.click();
    }
}

export default new LearnPage();
