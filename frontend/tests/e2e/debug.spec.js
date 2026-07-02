import { test, expect } from "@playwright/test";

test.skip("debug registration form", async ({ page }) => {
  await page.goto("/register");
  await page.waitForLoadState("networkidle");
  await page.waitForTimeout(1000);

  await page.screenshot({ path: "debug-register.png", fullPage: true });

  const combobox = page.getByRole("combobox", { name: /role/i });
  console.log("combobox count:", await combobox.count());
  if (await combobox.count() > 0) {
    console.log("combobox tag:", await combobox.evaluate(el => el.tagName));
    console.log("combobox role:", await combobox.getAttribute("role"));
    console.log("combobox aria-label:", await combobox.getAttribute("aria-label"));
    console.log("combobox aria-labelledby:", await combobox.getAttribute("aria-labelledby"));
  }

  const allComboboxes = page.locator('[role="combobox"]');
  console.log("all comboboxes:", await allComboboxes.count());
  for (let i = 0; i < await allComboboxes.count(); i++) {
    const cb = allComboboxes.nth(i);
    console.log(`  combo ${i}: aria-label=${await cb.getAttribute("aria-label")}, aria-labelledby=${await cb.getAttribute("aria-labelledby")}`);
  }

  const allOptions = page.locator('[role="option"]');
  console.log("all options before click:", await allOptions.count());

  await combobox.click();
  await page.waitForTimeout(500);

  console.log("all options after click:", await allOptions.count());
  for (let i = 0; i < await allOptions.count(); i++) {
    const opt = allOptions.nth(i);
    console.log(`  option ${i}: text=${await opt.textContent()}, aria-label=${await opt.getAttribute("aria-label")}`);
  }

  await page.screenshot({ path: "debug-register-after.png", fullPage: true });

  // Try clicking via JavaScript
  await page.evaluate(() => {
    const select = document.querySelector('.v-select');
    if (select) select.click();
  });
});
