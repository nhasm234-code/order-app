import { test, expect } from '@playwright/test';

const STUDENT_ID = '20231047';

test.describe('Order form UI', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('/');
  });

  test(`${STUDENT_ID} places a valid order and sees PAID`, async ({ page }) => {
    await page.getByLabel('Customer ID').fill(STUDENT_ID);
    await page.getByLabel('Quantity').fill('2');
    await page.getByLabel('Unit price').fill('30');

    await page.getByRole('button', { name: 'Place order' }).click();

    await expect(page.getByText('PAID')).toBeVisible();
    await expect(page.getByText('total 60')).toBeVisible();
  });

  test(`${STUDENT_ID} enters an invalid quantity and sees the error`, async ({ page }) => {
    await page.getByLabel('Customer ID').fill(STUDENT_ID);
    await page.getByLabel('Quantity').fill('0');
    await page.getByLabel('Unit price').fill('30');

    await page.getByRole('button', { name: 'Place order' }).click();

    await expect(page.getByText('Request rejected')).toBeVisible();
    await expect(page.getByText('Quantity must be positive')).toBeVisible();
  });
});
