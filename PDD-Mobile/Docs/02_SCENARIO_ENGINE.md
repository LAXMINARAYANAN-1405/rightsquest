# Scenario Engine Specification & Flow Diagrams

> **HIGHEST PRIORITY DOCUMENTATION**  
> This document specifies the exact architecture, decision tree branching, state transitions, gamification mechanics, database updates, and workflow logic of the RightsQuest Scenario Engine. It covers all **4 Law Categories** and **all 20 Scenarios**, complete with Mermaid flow diagrams for every scenario.

---

## Table of Contents
1. [Scenario Engine Architecture & Mechanics](#1-scenario-engine-architecture--mechanics)
2. [Rent & Tenancy Law (`rent-law`)](#2-rent--tenancy-law-rent-law)
   - [Scenario 1.1: Excessive Security Deposit Demand (`rent_1`)](#scenario-11-excessive-security-deposit-demand-rent_1)
   - [Scenario 1.2: Deposit Not Returned (`rent_2`)](#scenario-12-deposit-not-returned-rent_2)
   - [Scenario 1.3: Unregistered Agreement (`rent_3`)](#scenario-13-unregistered-agreement-rent_3)
   - [Scenario 1.4: Sudden Rent Increase (`rent_4`)](#scenario-14-sudden-rent-increase-rent_4)
   - [Scenario 1.5: Eviction Without Notice (`rent_5`)](#scenario-15-eviction-without-notice-rent_5)
3. [Wage & Salary Law (`wage-law`)](#3-wage--salary-law-wage-law)
   - [Scenario 2.1: Unpaid Salary (`wage_unpaid_salary`)](#scenario-21-unpaid-salary-wage_unpaid_salary)
   - [Scenario 2.2: Below Minimum Wage (`wage_below_minimum`)](#scenario-22-below-minimum-wage-wage_below_minimum)
   - [Scenario 2.3: No Payslip Provided (`wage_no_payslip`)](#scenario-23-no-payslip-provided-wage_no_payslip)
   - [Scenario 2.4: Unpaid Overtime (`wage_unpaid_overtime`)](#scenario-24-unpaid-overtime-wage_unpaid_overtime)
   - [Scenario 2.5: Delayed Wages (`wage_delayed_payment`)](#scenario-25-delayed-wages-wage_delayed_payment)
4. [Consumer Protection Law (`consumer-protection-act`)](#4-consumer-protection-law-consumer-protection-act)
   - [Scenario 3.1: Warranty Claim Denied (`consumer_warranty_denied`)](#scenario-31-warranty-claim-denied-consumer_warranty_denied)
   - [Scenario 3.2: Defective Product (`consumer_defective_product`)](#scenario-32-defective-product-consumer_defective_product)
   - [Scenario 3.3: Service Not Delivered (`consumer_service_not_delivered`)](#scenario-33-service-not-delivered-consumer_service_not_delivered)
   - [Scenario 3.4: False Advertisement (`consumer_false_advertisement`)](#scenario-34-false-advertisement-consumer_false_advertisement)
   - [Scenario 3.5: Online Delivery Issue (`consumer_online_delivery_issue`)](#scenario-35-online-delivery-issue-consumer_online_delivery_issue)
5. [POSH Act (`posh-act`)](#5-posh-act-posh-act)
   - [Scenario 4.1: Complaint Ignored (`posh_complaint_ignored`)](#scenario-41-complaint-ignored-posh_complaint_ignored)
   - [Scenario 4.2: Verbal Harassment (`posh_verbal_harassment`)](#scenario-42-verbal-harassment-posh_verbal_harassment)
   - [Scenario 4.3: Retaliation After Complaint (`posh_retaliation_post_complaint`)](#scenario-43-retaliation-after-complaint-posh_retaliation_post_complaint)
   - [Scenario 4.4: No ICC in Office (`posh_no_icc_office`)](#scenario-44-no-icc-in-office-posh_no_icc_office)
   - [Scenario 4.5: Work From Home Harassment (`posh_wfh_harassment`)](#scenario-45-work-from-home-harassment-posh_wfh_harassment)

---

## 1. Scenario Engine Architecture & Mechanics

The RightsQuest Scenario Engine operates as a state machine managed by `ScenarioPlayerViewModel`.

### Stage Types & Classifications
1. **`CONTEXT` Stage:** Presents the initial real-world legal dilemma and 3 distinct choice options.
2. **`OUTCOME` Stage:** Displays the immediate consequence of the selected choice.
   - **`SUCCESS` Path:** Legally correct decision. Unlocks completion flow and summary.
   - **`LOSS` Path:** Passive or legal-surrender decision resulting in financial/rights loss. Triggers retry loop.
   - **`WARNING` Path:** Aggressive or non-optimal decision causing conflict escalation. Triggers retry loop.
3. **`SUMMARY` Stage:** Provides structured learning recap (Legal Acts/Sections cited, Key Actions, Required Documents).

### Core Engine Rules
* **XP Awarded:**
  * **+100 XP** upon reaching a `SUCCESS` outcome and completing the scenario.
  * **+20 XP** upon bookmarking the legal summary to the user's library.
* **Retry Behavior:**
  * When a user hits a `LOSS` or `WARNING` outcome, tapping **Continue** triggers `retry()`.
  * `retry()` increments `retryCount` by 1 and returns `currentStageId` back to `"$id-start"`.
  * Previously selected choices are recorded in `exploredChoices` set, remaining visible/disabled to guide the learner toward the correct path.
* **Progress Updates:**
  * Writes entry into Room table `completed_scenarios` with timestamp.
  * Updates `user_stats` table in Room (adds +100 XP, updates streak, checks badges).
  * Syncs updated `totalXP`, `currentStreak`, and `lastActiveDate` to Firestore collection `users/{uid}`.
* **Completion Flow:**
  * Triggers `CelebrationLayer` (confetti animation).
  * Displays XP count-up animation (+100 XP).
  * Evaluates Legal Rank percentage `(completedCount / 20) * 100`. If threshold passed, unlocks rank tier alert (e.g. "Rights Explorer").
  * Provides CTAs: **Next Recommended Scenario** (auto-selected adaptive progression) or **Return to Law Overview**.

---

## 2. Rent & Tenancy Law (`rent-law`)

### Scenario 1.1: Excessive Security Deposit Demand (`rent_1`)
* **Context:** Renting a 2BHK in Chennai for ₹10,000/month. Landlord demands ₹40,000 advance deposit (4 months rent), which feels unusually high.
* **Choices:**
  * `c1`: Agree and pay immediately $\rightarrow$ **`outcome_loss`** ("Financial Pressure")
  * `c2`: Ask whether the amount is legally reasonable $\rightarrow$ **`outcome_success`** ("Smart Negotiation")
  * `c3`: Leave the house and search elsewhere $\rightarrow$ **`outcome_warning`** ("Safe but Difficult Decision")
* **Success Condition:** `c2` selected. Calms negotiation, checks rental norms.
* **Summary Key Takeaway:** Verify advance deposits, request written agreements, compare local rental norms, retain payment proof.

```mermaid
flowchart TD
    Start["rent_1: Context (Start)<br>Landlord demands ₹40k deposit for ₹10k rent"] --> Choice1["c1: Agree & pay immediately"]
    Start --> Choice2["c2: Ask if legally reasonable"]
    Start --> Choice3["c3: Leave & search elsewhere"]
    
    Choice1 --> Loss["outcome_loss: Financial Pressure<br>(LOSS)"]
    Choice2 --> Success["outcome_success: Smart Negotiation<br>(SUCCESS - +100 XP)"]
    Choice3 --> Warn["outcome_warning: Safe but Difficult<br>(WARNING)"]
    
    Loss --> Retry1["Tap Continue -> Retry Engine<br>(retryCount + 1)"] --> Start
    Warn --> Retry2["Tap Continue -> Retry Engine<br>(retryCount + 1)"] --> Start
    
    Success --> Summary["final_summary: Summary Stage<br>(+20 XP if Bookmarked)"]
    Summary --> Completion["Completed Screen<br>(Confetti, Next Scenario CTA)"]
```

---

### Scenario 1.2: Deposit Not Returned (`rent_2`)
* **Context:** Vacating after 2 years. Landlord refuses to return ₹50,000 deposit claiming high painting/repair costs without bill proof.
* **Choices:**
  * `c1`: Accept the loss quietly $\rightarrow$ **`outcome_loss`** ("Money Lost")
  * `c2`: Ask for repair bills and written explanation $\rightarrow$ **`outcome_success`** ("Responsible Action")
  * `c3`: Fight aggressively with the landlord $\rightarrow$ **`outcome_warning`** ("Situation Escalated")
* **Success Condition:** `c2` selected. Formal written communication for deposit deduction justification.
* **Summary Key Takeaway:** Retain rental payment records, request written repair bills, take photos before vacating.

```mermaid
flowchart TD
    Start["rent_2: Context (Start)<br>Landlord holds ₹50k deposit without bills"] --> Choice1["c1: Accept loss quietly"]
    Start --> Choice2["c2: Ask for bills & written explanation"]
    Start --> Choice3["c3: Fight aggressively"]
    
    Choice1 --> Loss["outcome_loss: Money Lost<br>(LOSS)"]
    Choice2 --> Success["outcome_success: Responsible Action<br>(SUCCESS - +100 XP)"]
    Choice3 --> Warn["outcome_warning: Situation Escalated<br>(WARNING)"]
    
    Loss --> Retry1["Retry Engine"] --> Start
    Warn --> Retry2["Retry Engine"] --> Start
    Success --> Summary["final_summary: Summary Stage"] --> Completion["Completed Screen"]
```

---

### Scenario 1.3: Unregistered Agreement (`rent_3`)
* **Context:** Landlord asks you to move in immediately without signing paperwork, stating "Just trust me."
* **Choices:**
  * `c1`: Move in without agreement $\rightarrow$ **`outcome_loss`** ("No Proof")
  * `c2`: Request written rental agreement $\rightarrow$ **`outcome_success`** ("Protected Decision")
  * `c3`: Pay only small advance first $\rightarrow$ **`outcome_warning`** ("Temporary Safety")
* **Success Condition:** `c2` selected. Clear written rental contract protecting both parties.
* **Summary Key Takeaway:** Written agreements prevent disputes; verify rent and deposit terms; retain signed copies.

```mermaid
flowchart TD
    Start["rent_3: Context (Start)<br>Landlord insists on no written agreement"] --> Choice1["c1: Move in without agreement"]
    Start --> Choice2["c2: Request written rental agreement"]
    Start --> Choice3["c3: Pay small advance only"]
    
    Choice1 --> Loss["outcome_loss: No Proof<br>(LOSS)"]
    Choice2 --> Success["outcome_success: Protected Decision<br>(SUCCESS - +100 XP)"]
    Choice3 --> Warn["outcome_warning: Temporary Safety<br>(WARNING)"]
    
    Loss --> Retry1["Retry Engine"] --> Start
    Warn --> Retry2["Retry Engine"] --> Start
    Success --> Summary["final_summary: Summary Stage"] --> Completion["Completed Screen"]
```

---

### Scenario 1.4: Sudden Rent Increase (`rent_4`)
* **Context:** Landlord abruptly raises rent by ₹5,000/month without prior notice or discussion.
* **Choices:**
  * `c1`: Pay immediately without asking $\rightarrow$ **`outcome_loss`** ("Financial Stress")
  * `c2`: Ask for advance notice and explanation $\rightarrow$ **`outcome_success`** ("Balanced Discussion")
  * `c3`: Stop paying rent completely $\rightarrow$ **`outcome_warning`** ("New Conflict")
* **Success Condition:** `c2` selected. Respectful discussion requesting statutory notice period.
* **Summary Key Takeaway:** Notice periods are legally required for rent increases; avoid withholding rent completely.

```mermaid
flowchart TD
    Start["rent_4: Context (Start)<br>Sudden ₹5,000 rent hike without notice"] --> Choice1["c1: Pay immediately without asking"]
    Start --> Choice2["c2: Ask for advance notice & explanation"]
    Start --> Choice3["c3: Stop paying rent completely"]
    
    Choice1 --> Loss["outcome_loss: Financial Stress<br>(LOSS)"]
    Choice2 --> Success["outcome_success: Balanced Discussion<br>(SUCCESS - +100 XP)"]
    Choice3 --> Warn["outcome_warning: New Conflict<br>(WARNING)"]
    
    Loss --> Retry1["Retry Engine"] --> Start
    Warn --> Retry2["Retry Engine"] --> Start
    Success --> Summary["final_summary: Summary Stage"] --> Completion["Completed Screen"]
```

---

### Scenario 1.5: Eviction Without Notice (`rent_5`)
* **Context:** Landlord demands you vacate within 2 days without giving written notice.
* **Choices:**
  * `c1`: Leave immediately out of fear $\rightarrow$ **`outcome_loss`** ("Stressful Exit")
  * `c2`: Request proper notice and discuss timeline $\rightarrow$ **`outcome_success`** ("Organized Resolution")
  * `c3`: Argue aggressively $\rightarrow$ **`outcome_warning`** ("Conflict Increased")
* **Success Condition:** `c2` selected. Invoke legal requirement of notice period for eviction.
* **Summary Key Takeaway:** Eviction requires proper legal notice; stay calm and request written transition timelines.

```mermaid
flowchart TD
    Start["rent_5: Context (Start)<br>Demand to vacate within 2 days without notice"] --> Choice1["c1: Leave immediately out of fear"]
    Start --> Choice2["c2: Request proper notice & timeline"]
    Start --> Choice3["c3: Argue aggressively"]
    
    Choice1 --> Loss["outcome_loss: Stressful Exit<br>(LOSS)"]
    Choice2 --> Success["outcome_success: Organized Resolution<br>(SUCCESS - +100 XP)"]
    Choice3 --> Warn["outcome_warning: Conflict Increased<br>(WARNING)"]
    
    Loss --> Retry1["Retry Engine"] --> Start
    Warn --> Retry2["Retry Engine"] --> Start
    Success --> Summary["final_summary: Summary Stage"] --> Completion["Completed Screen"]
```

---

## 3. Wage & Salary Law (`wage-law`)

### Scenario 2.1: Unpaid Salary (`wage_unpaid_salary`)
* **Context:** Employer has delayed salary for 2 months citing "financial difficulties."
* **Choices:**
  * `c1`: Wait indefinitely without asking $\rightarrow$ **`outcome_loss`** ("Lost Wages")
  * `c2`: Send a formal written request for unpaid wages $\rightarrow$ **`outcome_success`** ("Professional Approach")
  * `c3`: Argue and stop coming to work immediately $\rightarrow$ **`outcome_warning`** ("Risky Move")
* **Success Condition:** `c2` selected. Formal written record under Payment of Wages Act, 1936.
* **Summary Key Takeaway:** Salaries must be paid on time; send written reminders; complaint to Labour Commissioner.

```mermaid
flowchart TD
    Start["wage_unpaid_salary: Context (Start)<br>2 months salary withheld by employer"] --> Choice1["c1: Wait indefinitely without asking"]
    Start --> Choice2["c2: Send formal written request"]
    Start --> Choice3["c3: Argue & stop working abruptly"]
    
    Choice1 --> Loss["outcome_loss: Lost Wages<br>(LOSS)"]
    Choice2 --> Success["outcome_success: Professional Approach<br>(SUCCESS - +100 XP)"]
    Choice3 --> Warn["outcome_warning: Risky Move<br>(WARNING)"]
    
    Loss --> Retry1["Retry Engine"] --> Start
    Warn --> Retry2["Retry Engine"] --> Start
    Success --> Summary["final_summary: Summary Stage"] --> Completion["Completed Screen"]
```

---

### Scenario 2.2: Below Minimum Wage (`wage_below_minimum`)
* **Context:** Factory daily wage is lower than state-mandated minimum wage under Minimum Wages Act, 1948.
* **Choices:**
  * `c1`: Accept low pay because finding a job is hard $\rightarrow$ **`outcome_loss`** ("Exploitation Continued")
  * `c2`: Gather evidence and report to the Labour Department $\rightarrow$ **`outcome_success`** ("Legal Protection")
  * `c3`: Complain directly to supervisor aggressively $\rightarrow$ **`outcome_warning`** ("Job Risk")
* **Success Condition:** `c2` selected. Collect pay slips/attendance proof before filing Labour Department report.
* **Summary Key Takeaway:** Minimum Wages Act 1948 guarantees base pay; gather proof before reporting violations.

```mermaid
flowchart TD
    Start["wage_below_minimum: Context (Start)<br>Factory pay below statutory minimum wage"] --> Choice1["c1: Accept low pay out of fear"]
    Start --> Choice2["c2: Gather evidence & report to Labour Dept"]
    Start --> Choice3["c3: Complain aggressively to supervisor"]
    
    Choice1 --> Loss["outcome_loss: Exploitation Continued<br>(LOSS)"]
    Choice2 --> Success["outcome_success: Legal Protection<br>(SUCCESS - +100 XP)"]
    Choice3 --> Warn["outcome_warning: Job Risk<br>(WARNING)"]
    
    Loss --> Retry1["Retry Engine"] --> Start
    Warn --> Retry2["Retry Engine"] --> Start
    Success --> Summary["final_summary: Summary Stage"] --> Completion["Completed Screen"]
```

---

### Scenario 2.3: No Payslip Provided (`wage_no_payslip`)
* **Context:** Employer deposits lumpsum salary without issuing payslips showing PF, ESI, or tax deductions.
* **Choices:**
  * `c1`: Ignore it as long as money comes in $\rightarrow$ **`outcome_loss`** ("Hidden Deductions")
  * `c2`: Formally request payslips via email to track deductions $\rightarrow$ **`outcome_success`** ("Transparency Achieved")
  * `c3`: Ask verbally once and forget about it $\rightarrow$ **`outcome_warning`** ("No Proof")
* **Success Condition:** `c2` selected. Written request for payslips under Payment of Wages Act.
* **Summary Key Takeaway:** Payslips are legally mandatory; verify PF/EPFO contributions online.

```mermaid
flowchart TD
    Start["wage_no_payslip: Context (Start)<br>No payslips issued; PF/ESI deductions unknown"] --> Choice1["c1: Ignore as long as money comes"]
    Start --> Choice2["c2: Formally request payslips via email"]
    Start --> Choice3["c3: Ask verbally once & forget"]
    
    Choice1 --> Loss["outcome_loss: Hidden Deductions<br>(LOSS)"]
    Choice2 --> Success["outcome_success: Transparency Achieved<br>(SUCCESS - +100 XP)"]
    Choice3 --> Warn["outcome_warning: No Proof<br>(WARNING)"]
    
    Loss --> Retry1["Retry Engine"] --> Start
    Warn --> Retry2["Retry Engine"] --> Start
    Success --> Summary["final_summary: Summary Stage"] --> Completion["Completed Screen"]
```

---

### Scenario 2.4: Unpaid Overtime (`wage_unpaid_overtime`)
* **Context:** Working 10–12 hours daily in factory, but paid only for 8 hours without overtime rates.
* **Choices:**
  * `c1`: Accept it to avoid losing job $\rightarrow$ **`outcome_loss`** ("Free Labor")
  * `c2`: Record overtime hours and request legal OT pay (double rate) $\rightarrow$ **`outcome_success`** ("Fair Compensation")
  * `c3`: Refuse to work beyond 8 hours suddenly $\rightarrow$ **`outcome_warning`** ("Management Retaliation")
* **Success Condition:** `c2` selected. Log hours and cite Factories Act, 1948 (Mandates 2x double rate for OT).
* **Summary Key Takeaway:** Overtime must be paid at 2x rate under Factories Act; maintain personal attendance logs.

```mermaid
flowchart TD
    Start["wage_unpaid_overtime: Context (Start)<br>10-12 hr shifts paid at 8 hr basic rate"] --> Choice1["c1: Accept to avoid losing job"]
    Start --> Choice2["c2: Record OT hours & demand 2x rate"]
    Start --> Choice3["c3: Refuse work abruptly mid-shift"]
    
    Choice1 --> Loss["outcome_loss: Free Labor<br>(LOSS)"]
    Choice2 --> Success["outcome_success: Fair Compensation<br>(SUCCESS - +100 XP)"]
    Choice3 --> Warn["outcome_warning: Management Retaliation<br>(WARNING)"]
    
    Loss --> Retry1["Retry Engine"] --> Start
    Warn --> Retry2["Retry Engine"] --> Start
    Success --> Summary["final_summary: Summary Stage"] --> Completion["Completed Screen"]
```

---

### Scenario 2.5: Delayed Wages (`wage_delayed_payment`)
* **Context:** Salary paid 15–20 days late every month, causing loan defaults.
* **Choices:**
  * `c1`: Take personal loans to cover gap $\rightarrow$ **`outcome_loss`** ("Debt Trap")
  * `c2`: Unite with coworkers and send joint notice for timely pay $\rightarrow$ **`outcome_success`** ("Collective Bargaining")
  * `c3`: Shout at HR manager $\rightarrow$ **`outcome_warning`** ("Professional Damage")
* **Success Condition:** `c2` selected. Collective bargaining under Payment of Wages Act (wages due by 7th/10th).
* **Summary Key Takeaway:** Statutory deadline for salary is 7th/10th of month; collective worker representation is legally protected.

```mermaid
flowchart TD
    Start["wage_delayed_payment: Context (Start)<br>Salary delayed 15-20 days monthly"] --> Choice1["c1: Take personal loans to cover gap"]
    Start --> Choice2["c2: Unite with coworkers for joint notice"]
    Start --> Choice3["c3: Shout at HR manager"]
    
    Choice1 --> Loss["outcome_loss: Debt Trap<br>(LOSS)"]
    Choice2 --> Success["outcome_success: Collective Bargaining<br>(SUCCESS - +100 XP)"]
    Choice3 --> Warn["outcome_warning: Professional Damage<br>(WARNING)"]
    
    Loss --> Retry1["Retry Engine"] --> Start
    Warn --> Retry2["Retry Engine"] --> Start
    Success --> Summary["final_summary: Summary Stage"] --> Completion["Completed Screen"]
```

---

## 4. Consumer Protection Law (`consumer-protection-act`)

### Scenario 3.1: Warranty Claim Denied (`consumer_warranty_denied`)
* **Context:** ₹35,000 TV screen goes black after 6 months. Tech verbally claims "water damage" without proof, demanding ₹12,000.
* **Choices:**
  * `c1`: Accept diagnosis and pay ₹12,000 $\rightarrow$ **`consumer_warranty_loss`** ("Unwarranted Repair Payment")
  * `c2`: File complaint on National Consumer Helpline (NCH 1915) $\rightarrow$ **`consumer_warranty_success`** ("NCH Victory")
  * `c3`: Post online and shame company on social media $\rightarrow$ **`consumer_warranty_warning`** ("Counter-Threats")
* **Success Condition:** `c2` selected. NCH 1915 grievance filing under Consumer Protection Act (CPA) 2019 Section 2(47).
* **Summary Key Takeaway:** Demand written technical inspection report; NCH 1915 is fast dispute resolution tool.

```mermaid
flowchart TD
    Start["consumer_warranty_denied: Context<br>Verbal water-damage claim denying TV warranty"] --> Choice1["c1: Pay ₹12,000 repair fee"]
    Start --> Choice2["c2: File complaint on NCH 1915"]
    Start --> Choice3["c3: Shame company on social media"]
    
    Choice1 --> Loss["consumer_warranty_loss: Unwarranted Payment<br>(LOSS)"]
    Choice2 --> Success["consumer_warranty_success: NCH Victory<br>(SUCCESS - +100 XP)"]
    Choice3 --> Warn["consumer_warranty_warning: Defamation Threat<br>(WARNING)"]
    
    Loss --> Retry1["Retry Engine"] --> Start
    Warn --> Retry2["Retry Engine"] --> Start
    Success --> Summary["consumer_warranty_final_summary: Summary"] --> Completion["Completed Screen"]
```

---

### Scenario 3.2: Defective Product (`consumer_defective_product`)
* **Context:** Mixer grinder motor overheats and emits smoke within 5 days. Seller refuses replacement alleging misuse.
* **Choices:**
  * `c1`: Request replacement under policy with formal support ticket $\rightarrow$ **`consumer_defective_success`** ("Replacement Approved")
  * `c2`: Continue using dangerous product $\rightarrow$ **`consumer_defective_loss`** ("Hazardous Failure")
  * `c3`: Threaten seller aggressively on social media $\rightarrow$ **`consumer_defective_warning`** ("Defamation Threat")
* **Success Condition:** `c1` selected. Document video evidence of smoke; cite CPA 2019 Product Liability (Section 84).
* **Summary Key Takeaway:** Right to Safety (Section 2(9)); preserve unboxing and defect video proof.

```mermaid
flowchart TD
    Start["consumer_defective_product: Context<br>Mixer grinder motor smokes in 5 days"] --> Choice1["c1: File formal support ticket with video"]
    Start --> Choice2["c2: Continue using smoking appliance"]
    Start --> Choice3["c3: Threaten seller on social media"]
    
    Choice1 --> Success["consumer_defective_success: Replacement Approved<br>(SUCCESS - +100 XP)"]
    Choice2 --> Loss["consumer_defective_loss: Hazardous Fire<br>(LOSS)"]
    Choice3 --> Warn["consumer_defective_warning: Legal Notice<br>(WARNING)"]
    
    Loss --> Retry1["Retry Engine"] --> Start
    Warn --> Retry2["Retry Engine"] --> Start
    Success --> Summary["consumer_defective_final_summary: Summary"] --> Completion["Completed Screen"]
```

---

### Scenario 3.3: Service Not Delivered (`consumer_service_not_delivered`)
* **Context:** Paid ₹15,000 advance for appliance installation. Technicians never arrive, company delays refund indefinitely.
* **Choices:**
  * `c1`: Send formal written complaint requesting refund with deadline $\rightarrow$ **`consumer_service_success`** ("Refund & Compensation")
  * `c2`: Ignore issue and wait indefinitely $\rightarrow$ **`consumer_service_loss`** ("Money & Refund Lost")
  * `c3`: Pay additional unofficial "priority charge" of ₹2,000 to technician $\rightarrow$ **`consumer_service_warning`** ("Unofficial Scam Victim")
* **Success Condition:** `c1` selected. Invoke "Deficiency in Service" (Section 2(11)).
* **Summary Key Takeaway:** Pre-paid unfulfilled services mandate full refund under CPA 2019.

```mermaid
flowchart TD
    Start["consumer_service_not_delivered: Context<br>₹15k advance paid but service not delivered"] --> Choice1["c1: Send formal written refund demand"]
    Start --> Choice2["c2: Wait indefinitely for callbacks"]
    Start --> Choice3["c3: Pay unofficial ₹2k priority cash"]
    
    Choice1 --> Success["consumer_service_success: Refund Granted<br>(SUCCESS - +100 XP)"]
    Choice2 --> Loss["consumer_service_loss: Refund Lost<br>(LOSS)"]
    Choice3 --> Warn["consumer_service_warning: Scam Victim<br>(WARNING)"]
    
    Loss --> Retry1["Retry Engine"] --> Start
    Warn --> Retry2["Retry Engine"] --> Start
    Success --> Summary["consumer_service_final_summary: Summary"] --> Completion["Completed Screen"]
```

---

### Scenario 3.4: False Advertisement (`consumer_false_advertisement`)
* **Context:** Phone advertised as "100% waterproof up to 5m" fails in light rain. Warranty denied for liquid ingress.
* **Choices:**
  * `c1`: Collect ad proof and file misleading advertisement complaint $\rightarrow$ **`consumer_false_advertisement_success`** ("Claim Resolved")
  * `c2`: Accept company excuse and pay ₹8,000 repair cost $\rightarrow$ **`consumer_false_advertisement_loss`** ("Unwarranted Expense")
  * `c3`: Post exaggerated fake claims online saying phone exploded $\rightarrow$ **`consumer_false_advertisement_warning`** ("Fake Accusation Risk")
* **Success Condition:** `c1` selected. Report misleading ad to CCPA under Section 2(28).
* **Summary Key Takeaway:** Advertised claims act as express warranties; CCPA penalizes deceptive ads.

```mermaid
flowchart TD
    Start["consumer_false_advertisement: Context<br>'100% Waterproof' ad phone fails in rain"] --> Choice1["c1: Collect ad proof & report to NCH/CCPA"]
    Start --> Choice2["c2: Pay ₹8,000 repair cost out-of-pocket"]
    Start --> Choice3["c3: Post fake claim that phone exploded"]
    
    Choice1 --> Success["consumer_false_advertisement_success: Free Unit<br>(SUCCESS - +100 XP)"]
    Choice2 --> Loss["consumer_false_advertisement_loss: Unwarranted Cost<br>(LOSS)"]
    Choice3 --> Warn["consumer_false_advertisement_warning: Credibility Lost<br>(WARNING)"]
    
    Loss --> Retry1["Retry Engine"] --> Start
    Warn --> Retry2["Retry Engine"] --> Start
    Success --> Summary["consumer_false_advertisement_final_summary: Summary"] --> Completion["Completed Screen"]
```

---

### Scenario 3.5: Online Delivery Issue (`consumer_online_delivery_issue`)
* **Context:** Ordered ₹6,000 leather shoes online. Box delivered with cheap fake product. Customer support bot rejects return.
* **Choices:**
  * `c1`: Escalate to platform Grievance Officer with unboxing proof $\rightarrow$ **`consumer_delivery_success`** ("Refund Approved")
  * `c2`: Discard packaging and miss return deadline $\rightarrow$ **`consumer_delivery_loss`** ("Return Denied")
  * `c3`: Direct confront and threaten courier delivery agent $\rightarrow$ **`consumer_delivery_warning`** ("Misdirected Escalation")
* **Success Condition:** `c1` selected. Invoke CPA E-Commerce Rules 2020 (Grievance Officer escalation).
* **Summary Key Takeaway:** Keep unboxing videos and shipping labels; platforms are liable under E-Commerce Rules 2020.

```mermaid
flowchart TD
    Start["consumer_online_delivery_issue: Context<br>Fake shoes delivered; bot denies return"] --> Choice1["c1: Escalate to Grievance Officer with photos"]
    Start --> Choice2["c2: Discard box & miss 7-day window"]
    Start --> Choice3["c3: Confront & threaten delivery driver"]
    
    Choice1 --> Success["consumer_delivery_success: Full Refund<br>(SUCCESS - +100 XP)"]
    Choice2 --> Loss["consumer_delivery_loss: Return Rejected<br>(LOSS)"]
    Choice3 --> Warn["consumer_delivery_warning: Delayed Action<br>(WARNING)"]
    
    Loss --> Retry1["Retry Engine"] --> Start
    Warn --> Retry2["Retry Engine"] --> Start
    Success --> Summary["consumer_online_delivery_issue_final_summary: Summary"] --> Completion["Completed Screen"]
```

---

## 5. POSH Act (`posh-act`)

### Scenario 4.1: Complaint Ignored (`posh_complaint_ignored`)
* **Context:** Inappropriate sexual remarks from manager in 50-employee firm. HR asks you to wait past 90 days.
* **Choices:**
  * `c1`: Escalate to Local Complaints Committee (LCC) / District Officer $\rightarrow$ **`outcome_success`** ("Employer Held Accountable")
  * `c2`: Wait patiently as HR requested until 90 days expire $\rightarrow$ **`outcome_loss`** ("Hostile Environment")
  * `c3`: Confront manager aggressively in public meetings $\rightarrow$ **`outcome_warning`** ("Counter-Accusations")
* **Success Condition:** `c1` selected. Section 11(4) requires 90-day inquiry completion; LCC escalation invokes Section 26 fine (₹50,000).
* **Summary Key Takeaway:** File written complaints within 3 months; employer fined ₹50,000 for ignoring ICC duties.

```mermaid
flowchart TD
    Start["posh_complaint_ignored: Context<br>HR ignores POSH complaint past 90 days"] --> Choice1["c1: Escalate to LCC / District Officer"]
    Start --> Choice2["c2: Wait patiently as HR requested"]
    Start --> Choice3["c3: Confront manager in public meeting"]
    
    Choice1 --> Success["outcome_success: Employer Fined ₹50k<br>(SUCCESS - +100 XP)"]
    Choice2 --> Loss["outcome_loss: Inquiry Lapsed<br>(LOSS)"]
    Choice3 --> Warn["outcome_warning: Defamation Counter<br>(WARNING)"]
    
    Loss --> Retry1["Retry Engine"] --> Start
    Warn --> Retry2["Retry Engine"] --> Start
    Success --> Summary["final_summary: Summary Stage"] --> Completion["Completed Screen"]
```

---

### Scenario 4.2: Verbal Harassment (`posh_verbal_harassment`)
* **Context:** Senior colleague makes sexually suggestive jokes in meetings, claiming it is "harmless banter."
* **Choices:**
  * `c1`: Log comments, get witness statements, and file written ICC complaint $\rightarrow$ **`outcome_success`** ("Disciplinary Action")
  * `c2`: Laugh along or ignore to avoid team tension $\rightarrow$ **`outcome_loss`** ("Hostile Environment Solidified")
  * `c3`: Report verbally to HR without keeping written proof $\rightarrow$ **`outcome_warning`** ("Temporary Safety")
* **Success Condition:** `c1` selected. Section 2(n) explicitly covers verbal sexual comments; log date/time/witnesses.
* **Summary Key Takeaway:** Verbal jokes are illegal under Section 2(n); maintain detailed written incident logs.

```mermaid
flowchart TD
    Start["posh_verbal_harassment: Context<br>Sexually suggestive jokes framed as banter"] --> Choice1["c1: Log incidents & file ICC complaint"]
    Start --> Choice2["c2: Laugh along to avoid tension"]
    Start --> Choice3["c3: Report verbally without written log"]
    
    Choice1 --> Success["outcome_success: Formal Warning Issued<br>(SUCCESS - +100 XP)"]
    Choice2 --> Loss["outcome_loss: Harassment Escalated<br>(LOSS)"]
    Choice3 --> Warn["outcome_warning: Unprotected State<br>(WARNING)"]
    
    Loss --> Retry1["Retry Engine"] --> Start
    Warn --> Retry2["Retry Engine"] --> Start
    Success --> Summary["final_summary: Summary Stage"] --> Completion["Completed Screen"]
```

---

### Scenario 4.3: Retaliation After Complaint (`posh_retaliation_post_complaint`)
* **Context:** 2 weeks after filing POSH complaint against director, HR issues sudden forced transfer to another city.
* **Choices:**
  * `c1`: Submit written objection invoking Section 12 interim relief to stay transfer $\rightarrow$ **`outcome_success`** ("Transfer Stayed & Protected")
  * `c2`: Accept transfer and move to other city $\rightarrow$ **`outcome_loss`** ("Uprooted & Disadvantaged")
  * `c3`: Refuse transfer order and stop coming to work without written objections $\rightarrow$ **`outcome_warning`** ("Absconding Accusation")
* **Success Condition:** `c1` selected. Invoke Section 12 Interim Relief (Protects complainant from victimization; transfers respondent instead).
* **Summary Key Takeaway:** Section 12 guarantees anti-retaliation protection; complainant cannot be forcefully transferred.

```mermaid
flowchart TD
    Start["posh_retaliation_post_complaint: Context<br>Forced transfer order 2 weeks after POSH complaint"] --> Choice1["c1: Invoke Section 12 Interim Relief"]
    Start --> Choice2["c2: Accept transfer and relocate"]
    Start --> Choice3["c3: Stop working without written notice"]
    
    Choice1 --> Success["outcome_success: Transfer Stayed<br>(SUCCESS - +100 XP)"]
    Choice2 --> Loss["outcome_loss: Victim Retaliated<br>(LOSS)"]
    Choice3 --> Warn["outcome_warning: Absconding Charge<br>(WARNING)"]
    
    Loss --> Retry1["Retry Engine"] --> Start
    Warn --> Retry2["Retry Engine"] --> Start
    Success --> Summary["final_summary: Summary Stage"] --> Completion["Completed Screen"]
```

---

### Scenario 4.4: No ICC in Office (`posh_no_icc_office`)
* **Context:** Startup with 45 employees has no Internal Complaints Committee (ICC). HR claims "talk to CEO directly."
* **Choices:**
  * `c1`: Inform HR that companies with 10+ employees must legally have an ICC under Section 4 $\rightarrow$ **`outcome_success`** ("ICC Constituted")
  * `c2`: Accept informal verbal route with CEO $\rightarrow$ **`outcome_loss`** ("Unsafe Workplace")
  * `c3`: File direct complaint with LCC immediately $\rightarrow$ **`outcome_warning`** ("LCC Intervention & Fines")
* **Success Condition:** `c1` selected. Section 4 mandates ICC for 10+ employees (Presiding female officer + 2 staff + 1 external NGO member).
* **Summary Key Takeaway:** ICC is legally mandatory for 10+ employees; invalid composition makes proceedings null and void.

```mermaid
flowchart TD
    Start["posh_no_icc_office: Context<br>45-employee startup has no ICC"] --> Choice1["c1: Cite Section 4 requiring ICC for 10+ staff"]
    Start --> Choice2["c2: Talk to CEO informally"]
    Start --> Choice3["c3: Direct LCC complaint to fine firm"]
    
    Choice1 --> Success["outcome_success: ICC Constituted<br>(SUCCESS - +100 XP)"]
    Choice2 --> Loss["outcome_loss: Case Dismissed<br>(LOSS)"]
    Choice3 --> Warn["outcome_warning: Workplace Friction<br>(WARNING)"]
    
    Loss --> Retry1["Retry Engine"] --> Start
    Warn --> Retry2["Retry Engine"] --> Start
    Success --> Summary["final_summary: Summary Stage"] --> Completion["Completed Screen"]
```

---

### Scenario 4.5: Work From Home Harassment (`posh_wfh_harassment`)
* **Context:** Manager sends late-night 11:30 PM WhatsApp messages and demands camera stay on during 1-on-1 calls.
* **Choices:**
  * `c1`: Save chats/video call logs and file ICC complaint under virtual workplace rules $\rightarrow$ **`outcome_success`** ("Virtual Workplace Upheld")
  * `c2`: Ignore late-night messages because it occurs outside physical office $\rightarrow$ **`outcome_loss`** ("Harassment Escalated")
  * `c3`: Block manager on WhatsApp without reporting harassment $\rightarrow$ **`outcome_warning`** ("Victimized on Appraisals")
* **Success Condition:** `c1` selected. Section 2(o) "extended workplace" doctrine covers digital channels and WFH.
* **Summary Key Takeaway:** Virtual channels (Slack/WhatsApp/Zoom) fall strictly under POSH Act jurisdiction; preserve digital evidence.

```mermaid
flowchart TD
    Start["posh_wfh_harassment: Context<br>Late night WhatsApp harassment during WFH"] --> Choice1["c1: Save digital proof & file ICC complaint"]
    Start --> Choice2["c2: Ignore because it's outside office"]
    Start --> Choice3["c3: Block manager without reporting"]
    
    Choice1 --> Success["outcome_success: Manager Suspended<br>(SUCCESS - +100 XP)"]
    Choice2 --> Loss["outcome_loss: Harassment Worsened<br>(LOSS)"]
    Choice3 --> Warn["outcome_warning: Appraisal Retaliation<br>(WARNING)"]
    
    Loss --> Retry1["Retry Engine"] --> Start
    Warn --> Retry2["Retry Engine"] --> Start
    Success --> Summary["final_summary: Summary Stage"] --> Completion["Completed Screen"]
```
