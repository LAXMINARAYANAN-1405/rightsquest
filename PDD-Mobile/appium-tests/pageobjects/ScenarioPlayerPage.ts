import BasePage from './BasePage';

export class ScenarioPlayerPage extends BasePage {
    // Scenario UI Elements
    public get scenarioQuestionText() { return $('~text_scenario_question'); }
    public get optionA() { return $('~option_a'); }
    public get optionB() { return $('~option_b'); }
    public get optionC() { return $('~option_c'); }
    public get submitAnswerButton() { return $('~btn_submit_answer'); }
    
    // Result & Explanation Modal
    public get feedbackBanner() { return $('~banner_feedback'); }
    public get explanationText() { return $('~text_legal_explanation'); }
    public get nextScenarioButton() { return $('~btn_next_scenario'); }
    public get finishScenarioButton() { return $('~btn_finish_scenario'); }
    public get xpGainedBadge() { return $('~badge_xp_gained'); }

    // Actions
    public async selectOptionAndSubmit(option: 'A' | 'B' | 'C') {
        if (option === 'A') await this.optionA.click();
        else if (option === 'B') await this.optionB.click();
        else if (option === 'C') await this.optionC.click();
        await this.submitAnswerButton.click();
    }

    public async proceedToNextScenario() {
        if (await this.nextScenarioButton.isDisplayed()) {
            await this.nextScenarioButton.click();
        } else if (await this.finishScenarioButton.isDisplayed()) {
            await this.finishScenarioButton.click();
        }
    }
}

export default new ScenarioPlayerPage();
