package com.comprog2.service;

/**
 * Encapsulates deduction rules for payroll computation.
 */
public class DeductionCalculator {

    /**
     * Computes SSS contribution from the monthly gross salary.
     */
    public static double computeSSS(double grossSalary) {
        double baseContribution = 135.0;
        double increment = 22.5;
        double salaryStep = 500.0;
        double startingSalary = 3250.0;
        double maxContribution = 1125.0;

        if (grossSalary < startingSalary) {
            return baseContribution;
        }

        int n = (int) ((grossSalary - startingSalary) / salaryStep) + 1;
        return Math.min(baseContribution + increment * n, maxContribution);
    }

    /**
     * Computes the employee share of PhilHealth contribution.
     */
    public static double computePhilHealth(double grossSalary) {
        double premium = grossSalary * 0.03;
        if (grossSalary <= 10000) {
            premium = 300;
        } else if (grossSalary >= 60000) {
            premium = 1800;
        }
        return premium / 2;
    }

    /**
     * Computes Pag-IBIG contribution with its capped maximum.
     */
    public static double computePagIbig(double grossSalary) {
        double contribution;
        if (grossSalary <= 1500) {
            contribution = grossSalary * 0.01;
        } else {
            contribution = grossSalary * 0.02;
        }
        return Math.min(contribution, 100);
    }

    /**
     * Computes withholding tax using bracket rules.
     */
    public static double computeWithholdingTax(double taxableIncome) {
        if (taxableIncome <= 20832) {
            return 0;
        } else if (taxableIncome <= 33332) {
            return (taxableIncome - 20833) * 0.20;
        } else if (taxableIncome <= 66666) {
            return 2500 + ((taxableIncome - 33333) * 0.25);
        } else if (taxableIncome <= 166666) {
            return 10833 + ((taxableIncome - 66667) * 0.30);
        } else if (taxableIncome <= 666666) {
            return 40833.33 + ((taxableIncome - 166667) * 0.32);
        } else {
            return 200833.33 + ((taxableIncome - 666667) * 0.35);
        }
    }

    /**
     * Returns the complete deduction breakdown for a monthly gross amount.
     */
    public static DeductionBreakdown computeDeductions(double grossSalary) {
        double sss = computeSSS(grossSalary);
        double philHealth = computePhilHealth(grossSalary);
        double pagIbig = computePagIbig(grossSalary);
        double withholdingTax = computeWithholdingTax(grossSalary);
        return new DeductionBreakdown(sss, philHealth, pagIbig, withholdingTax);
    }

    public static class DeductionBreakdown {
        private final double sss;
        private final double philHealth;
        private final double pagIbig;
        private final double withholdingTax;

        public DeductionBreakdown(double sss, double philHealth, double pagIbig, double withholdingTax) {
            this.sss = sss;
            this.philHealth = philHealth;
            this.pagIbig = pagIbig;
            this.withholdingTax = withholdingTax;
        }

        public double getSss() {
            return sss;
        }

        public double getPhilHealth() {
            return philHealth;
        }

        public double getPagIbig() {
            return pagIbig;
        }

        public double getWithholdingTax() {
            return withholdingTax;
        }

        public double getTotal() {
            return sss + philHealth + pagIbig + withholdingTax;
        }
    }
}
