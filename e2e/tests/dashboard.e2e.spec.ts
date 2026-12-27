import { expect, test } from "@playwright/test";

test.describe("Phone Panel — Full-Stack E2E (Angular + Quarkus)", () => {
  test("carrega a home real, exibe bateria carregando, CPU em tempo real e filtra containers", async ({
    page,
  }) => {
    const consoleErrors: string[] = [];
    page.on("console", (msg) => {
      if (msg.type() === "error") consoleErrors.push(msg.text());
    });

    const apiPromise = page.waitForResponse(
      (res) => res.url().includes("/api/dashboard") && res.status() === 200,
    );

    await page.goto("/");
    await apiPromise;

    // Cabeçalho com nome do dispositivo vindo do backend real
    await expect(page.getByText("Galaxy A10s (Full-Stack E2E)")).toBeVisible();

    // Card de Bateria com selo explícito "Carregando" e 88%
    await expect(page.getByText("88%")).toBeVisible();
    await expect(page.getByText("Carregando", { exact: true }).first()).toBeVisible();
    await expect(page.getByText("34.5 °C")).toBeVisible();

    // Card de CPU em Tempo Real (vindo do /proc/stat real do host)
    await expect(page.getByText("CPU em Tempo Real")).toBeVisible();
    await expect(page.getByText("C0")).toBeVisible();

    // Card de Armazenamento e Memória RAM
    await expect(page.getByText("Armazenamento")).toBeVisible();
    await expect(page.getByText("Memória RAM")).toBeVisible();

    // Containers Docker vindos do Unix Domain Socket
    await expect(page.getByText("portainer", { exact: true })).toBeVisible();
    await expect(page.getByText("nightly-backup", { exact: true })).toBeVisible();
    await expect(page.getByRole("link", { name: /:9000/ })).toBeVisible();

    // Filtra apenas containers rodando
    await page.getByRole("radio", { name: /Rodando \(1\)/ }).click();
    await expect(page.getByText("portainer", { exact: true })).toBeVisible();
    await expect(page.getByText("nightly-backup", { exact: true })).toBeHidden();

    // Clique em Atualizar dispara nova chamada real na API Quarkus
    const refreshApi = page.waitForResponse(
      (res) => res.url().includes("/api/dashboard") && res.status() === 200,
    );
    await page.getByRole("button", { name: /Atualizar/ }).click();
    await refreshApi;

    expect(consoleErrors).toEqual([]);
  });
});
