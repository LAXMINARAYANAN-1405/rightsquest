/**
 * BasePage encapsulates common mobile interaction methods,
 * explicit waits, accessibility locator abstractions, and gesture helpers.
 */
export default class BasePage {
    /**
     * Finds an element using accessibility ID, resource ID, or text strategy.
     */
    protected async findElementByAccessibilityId(accessibilityId: string) {
        return await $(`~${accessibilityId}`);
    }

    protected async findElementByText(text: string) {
        return await $(`//*[@text="${text}" or @content-desc="${text}"]`);
    }

    protected async findElementByResourceId(resourceId: string) {
        return await $(`id=com.rightsquest.app:id/${resourceId}`);
    }

    /**
     * Explicit wait helper for element visibility.
     */
    public async waitForElementDisplayed(element: ChainablePromiseElement<WebdriverIO.Element>, timeoutMs: number = 10000): Promise<boolean> {
        return await element.waitForDisplayed({ timeout: timeoutMs });
    }

    /**
     * Performs a vertical scroll down gesture.
     */
    public async scrollDown(): Promise<void> {
        const { height, width } = await driver.getWindowSize();
        const startX = width / 2;
        const startY = height * 0.8;
        const endY = height * 0.2;

        await driver.performActions([
            {
                type: 'pointer',
                id: 'finger1',
                parameters: { pointerType: 'touch' },
                actions: [
                    { type: 'pointerMove', duration: 0, x: startX, y: startY },
                    { type: 'pointerDown', button: 0 },
                    { type: 'pointerMove', duration: 600, x: startX, y: endY },
                    { type: 'pointerUp', button: 0 }
                ]
            }
        ]);
        await driver.releaseActions();
    }

    /**
     * Performs a swipe left gesture for carousels.
     */
    public async swipeLeft(): Promise<void> {
        const { height, width } = await driver.getWindowSize();
        const startY = height / 2;
        const startX = width * 0.85;
        const endX = width * 0.15;

        await driver.performActions([
            {
                type: 'pointer',
                id: 'finger1',
                parameters: { pointerType: 'touch' },
                actions: [
                    { type: 'pointerMove', duration: 0, x: startX, y: startY },
                    { type: 'pointerDown', button: 0 },
                    { type: 'pointerMove', duration: 500, x: endX, y: startY },
                    { type: 'pointerUp', button: 0 }
                ]
            }
        ]);
        await driver.releaseActions();
    }

    /**
     * Checks if keyboard is displayed and hides it.
     */
    public async hideKeyboardIfShown(): Promise<void> {
        if (await driver.isKeyboardShown()) {
            await driver.hideKeyboard();
        }
    }
}
