import { test, expect } from "@playwright/test";

const createTestUser = () => ({
  email: `e2e_${Date.now()}_${Math.random().toString(36).slice(2, 8)}@test.com`,
  password: "TestPass123!",
  role: "ADMIN"
});

async function registerUser(page, user) {
  const logoutButton = page.getByRole("button", { name: /logout/i });
  const hasLogout = async () => logoutButton.isVisible({ timeout: 5000 }).catch(() => false);

  const performRegister = async () => {
    await page.goto("/register");
    await page.getByRole("textbox", { name: /email/i }).fill(user.email);
    await page.getByRole("textbox", { name: /password/i }).fill(user.password);
    await page.getByRole("combobox", { name: /role/i }).locator("..").click();
    await page.getByRole("option", { name: user.role }).click();
    await page.getByRole("button", { name: /register/i }).click();
  };

  const performLogin = async () => {
    await page.goto("/login");
    await page.getByRole("textbox", { name: /email/i }).fill(user.email);
    await page.getByRole("textbox", { name: /password/i }).fill(user.password);
    await page.getByRole("button", { name: /login/i }).click();
  };

  await performRegister();
  if (await hasLogout()) return;
  await performLogin();
  if (await hasLogout()) return;
  await performRegister();
  if (await hasLogout()) return;
  await performLogin();
  await expect(logoutButton).toBeVisible({ timeout: 15000 });
}

async function loginUser(page, user) {
  await page.goto("/login");
  await page.getByRole("textbox", { name: /email/i }).fill(user.email);
  await page.getByRole("textbox", { name: /password/i }).fill(user.password);
  await page.getByRole("button", { name: /login/i }).click();
  await expect(page.getByRole("button", { name: /logout/i })).toBeVisible({ timeout: 10000 });
}

async function createCategoryAndProduct(page, { categoryName, productName, price }) {
  await page.getByLabel(/category name/i).fill(categoryName);
  await page.getByRole("button", { name: /^Create$/ }).first().click();
  await expect(page.getByText(/category created with id/i)).toBeVisible({ timeout: 15000 });

  const categoryIdMatch = (await page.getByText(/category created with id \d+/i).textContent())?.match(/id (\d+)/i);
  const categoryId = categoryIdMatch ? categoryIdMatch[1] : "1";

  await page.getByLabel(/^name$/i).fill(productName);
  await page.getByLabel(/description/i).fill("Created by Playwright");
  await page.getByLabel(/price/i).fill(price);
  await page.getByLabel(/category id/i).fill(categoryId);
  await page.getByRole("button", { name: /^Create$/ }).nth(1).click();
  await expect(page.getByText(/product created/i)).toBeVisible({ timeout: 15000 });
}

let sharedUser;

test.beforeAll(async ({ browser }) => {
  const page = await browser.newPage();
  sharedUser = createTestUser();
  await registerUser(page, sharedUser);
  await page.close();
});

test.describe("Unauthenticated navigation", () => {
  test("home redirects to login", async ({ page }) => {
    await page.goto("/");
    await expect(page.getByText(/sign in/i)).toBeVisible();
  });

  test("login page renders", async ({ page }) => {
    await page.goto("/login");
    await expect(page.getByText(/access catalog and order management/i)).toBeVisible();
    await expect(page.getByRole("textbox", { name: /email/i })).toBeVisible();
    await expect(page.getByRole("textbox", { name: /password/i })).toBeVisible();
  });

  test("register page renders with link to login", async ({ page }) => {
    await page.goto("/register");
    await expect(page.getByText(/register and start using/i)).toBeVisible();
    await expect(page.getByRole("link", { name: /sign in/i })).toBeVisible();
  });

  test("catalog redirects unauthenticated to login", async ({ page }) => {
    await page.goto("/catalog");
    await expect(page.getByText(/sign in/i)).toBeVisible();
  });

  test("orders redirects unauthenticated to login", async ({ page }) => {
    await page.goto("/orders");
    await expect(page.getByText(/sign in/i)).toBeVisible();
  });
});

test.describe("Registration and login", () => {
  test("register new user and auto-redirect to catalog", async ({ page }) => {
    const user = createTestUser();
    await registerUser(page, user);

    await expect(page).toHaveURL(/\/catalog/);
    await expect(page.getByRole("button", { name: /logout/i })).toBeVisible();
  });

  test("logout and login with same credentials", async ({ page }) => {
    await loginUser(page, sharedUser);
    await page.getByRole("button", { name: /logout/i }).click();
    await page.waitForURL("/login");

    await loginUser(page, sharedUser);
  });
});

test.describe("Catalog CRUD", () => {
  test.beforeEach(async ({ page }) => {
    await loginUser(page, sharedUser);
  });

  test("create category and product", async ({ page }) => {
    const tag = `_${Date.now()}`;
    const categoryName = `Cat${tag}`;
    const productName = `E2EWidget${tag}`;

    await createCategoryAndProduct(page, { categoryName, productName, price: "49.99" });
  });

  test("soft-delete confirmation dialog opens", async ({ page }) => {
    const firstProductRow = page.getByRole("row").filter({ has: page.getByRole("button", { name: /delete/i }) }).first();
    await expect(firstProductRow).toBeVisible();
    await firstProductRow.getByRole("button", { name: /delete/i }).click();
    await expect(page.getByText(/are you sure/i)).toBeVisible();
    await page.getByRole("button", { name: /^No$/ }).click();
    await expect(page.getByText(/are you sure/i)).not.toBeVisible();
  });
});

test.describe("Order flow", () => {
  test.beforeEach(async ({ page }) => {
    await loginUser(page, sharedUser);
  });

  test("create order form accepts valid input", async ({ page }) => {
    await page.getByRole("link", { name: /orders/i }).click();
    await expect(page).toHaveURL(/\/orders/);
    await expect(page.getByRole("button", { name: /generate key/i })).toBeVisible();

    await page.getByRole("button", { name: /generate key/i }).click();
    const keyInput = page.getByRole("textbox", { name: /idempotency-key/i });
    const generatedKey = await keyInput.inputValue();
    expect(generatedKey).toMatch(/^[0-9a-f-]{36}$/);

    await page.getByRole("spinbutton", { name: /product id/i }).fill("1");
    await page.getByRole("spinbutton", { name: /quantity/i }).fill("2");
    await page.getByRole("spinbutton", { name: /unit price/i }).fill("29.99");
    await page.getByRole("button", { name: /add item/i }).click();
    await expect(page.getByRole("spinbutton", { name: /product id/i }).nth(1)).toBeVisible();
  });

  test("update status form accepts order and status", async ({ page }) => {
    await page.getByRole("link", { name: /orders/i }).click();
    await expect(page).toHaveURL(/\/orders/);
    await expect(page.getByRole("button", { name: /generate key/i })).toBeVisible();
    await page.getByRole("spinbutton", { name: /order id/i }).fill("1");
    await page.getByRole("combobox", { name: /status/i }).locator("..").click();
    await page.getByRole("option", { name: "CONFIRMED" }).click();
    await expect(page.getByRole("combobox", { name: /status/i })).toHaveValue("CONFIRMED");
  });
});

test.describe("UI features", () => {
  test.beforeEach(async ({ page }) => {
    await loginUser(page, sharedUser);
  });

  test("theme toggle switches dark/light", async ({ page }) => {
    const toggleBtn = page.getByTitle(/toggle theme/i);
    const initialIcon = await toggleBtn.locator("i").first().getAttribute("class");
    await toggleBtn.click();
    await page.waitForTimeout(300);
    const afterIcon = await toggleBtn.locator("i").first().getAttribute("class");
    expect(afterIcon).not.toBe(initialIcon);
  });

  test("keyboard shortcut t toggles theme", async ({ page }) => {
    const toggleBtn = page.getByTitle(/toggle theme/i);
    const before = await toggleBtn.locator("i").first().getAttribute("class");

    await page.locator("body").press("t");
    await page.waitForTimeout(300);

    const after = await toggleBtn.locator("i").first().getAttribute("class");
    expect(after).not.toBe(before);
  });

  test("keyboard shortcut 1 navigates to catalog", async ({ page }) => {
    await page.getByRole("link", { name: /orders/i }).click();
    await expect(page.getByText(/create order/i)).toBeVisible();
    await page.locator("body").press("1");
    await expect(page).toHaveURL(/\/catalog/);
    await expect(page.getByLabel(/category name/i)).toBeVisible();
  });

  test("keyboard shortcut 2 navigates to orders", async ({ page }) => {
    await page.locator("body").press("2");
    await expect(page.getByText(/create order/i)).toBeVisible();
  });

  test("keyboard shortcut ? shows help snackbar", async ({ page }) => {
    await page.locator("body").press("?");
    await expect(page.getByText(/keyboard:/i)).toBeVisible();
  });
});

test.describe("Form validation", () => {
  test("login form requires email and password", async ({ page }) => {
    await page.goto("/login");
    await page.getByRole("button", { name: /login/i }).click();
    await expect(page.getByText(/this field is required/i).first()).toBeVisible();
  });

  test("login form validates email format", async ({ page }) => {
    await page.goto("/login");
    await page.getByRole("textbox", { name: /email/i }).fill("notanemail");
    await page.getByRole("textbox", { name: /password/i }).fill("somepass");
    await page.getByRole("button", { name: /login/i }).click();
    await expect(page.getByText(/invalid email/i)).toBeVisible();
  });

  test("register form validates password minimum length", async ({ page }) => {
    await page.goto("/register");
    await page.getByRole("textbox", { name: /email/i }).fill("test@test.com");
    await page.getByRole("textbox", { name: /password/i }).fill("ab");
    await page.getByRole("button", { name: /register/i }).click();
    await expect(page.getByText(/at least 6 characters/i)).toBeVisible();
  });

  test("invalid login shows error snackbar", async ({ page }) => {
    await page.goto("/login");
    await page.getByRole("textbox", { name: /email/i }).fill("nonexistent@test.com");
    await page.getByRole("textbox", { name: /password/i }).fill("wrongpass");
    await page.getByRole("button", { name: /login/i }).click();
    await expect(page.getByText(/login failed/i)).toBeVisible();
  });
});

test.describe("Navigation", () => {
  test("nav bar links work when authenticated", async ({ page }) => {
    await loginUser(page, sharedUser);

    await page.getByRole("link", { name: /orders/i }).click();
    await expect(page.getByText(/create order/i)).toBeVisible();

    await page.getByRole("link", { name: /catalog/i }).click();
    await expect(page).toHaveURL(/\/catalog/);
    await expect(page.getByLabel(/category name/i)).toBeVisible();
  });

  test("register page has link to login and vice versa", async ({ page }) => {
    await page.goto("/register");
    await page.getByRole("link", { name: /sign in/i }).click();
    await expect(page.getByText(/sign in/i)).toBeVisible();

    await page.getByRole("link", { name: /create one/i }).click();
    await expect(page.getByText(/create account/i)).toBeVisible();
  });
});
