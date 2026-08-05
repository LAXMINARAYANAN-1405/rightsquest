import BasePage from './BasePage';

export class AuthPage extends BasePage {
    // Login Selectors
    public get loginTitle() { return $('//*[@text="Sign In"]'); }
    public get emailInput() { return $('~input_email'); }
    public get passwordInput() { return $('~input_password'); }
    public get loginButton() { return $('~btn_login'); }
    public get registerLink() { return $('~link_register'); }
    public get forgotPasswordLink() { return $('~link_forgot_password'); }
    public get googleSignInButton() { return $('~btn_google_signin'); }
    public get errorMessageText() { return $('~text_auth_error'); }

    // Register Selectors
    public get registerTitle() { return $('//*[@text="Create Account"]'); }
    public get fullNameInput() { return $('~input_full_name'); }
    public get confirmPasswordInput() { return $('~input_confirm_password'); }
    public get registerButton() { return $('~btn_register'); }
    public get termsCheckbox() { return $('~cb_terms_conditions'); }

    // Forgot Password Selectors
    public get resetPasswordButton() { return $('~btn_reset_password'); }
    public get resetSuccessMessage() { return $('~text_reset_success'); }

    // Actions
    public async login(email: string, pass: string) {
        await this.emailInput.setValue(email);
        await this.passwordInput.setValue(pass);
        await this.hideKeyboardIfShown();
        await this.loginButton.click();
    }

    public async register(name: string, email: string, pass: string) {
        await this.fullNameInput.setValue(name);
        await this.emailInput.setValue(email);
        await this.passwordInput.setValue(pass);
        await this.confirmPasswordInput.setValue(pass);
        await this.termsCheckbox.click();
        await this.hideKeyboardIfShown();
        await this.registerButton.click();
    }

    public async requestPasswordReset(email: string) {
        await this.forgotPasswordLink.click();
        await this.emailInput.setValue(email);
        await this.resetPasswordButton.click();
    }
}

export default new AuthPage();
