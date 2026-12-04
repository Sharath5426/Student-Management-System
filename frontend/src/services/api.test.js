import { afterEach, describe, expect, it, vi } from "vitest";
import api from "./api";

afterEach(() => {
    vi.unstubAllGlobals();
});

describe("API authentication", () => {
    it("attaches the stored bearer token to requests", async () => {
        vi.stubGlobal("localStorage", {
            getItem: vi.fn(() => "local-test-token")
        });

        let authorization;
        await api.get("/students", {
            adapter: async (config) => {
                authorization = config.headers.get("Authorization");
                return {
                    data: [],
                    status: 200,
                    statusText: "OK",
                    headers: {},
                    config
                };
            }
        });

        expect(authorization).toBe("Bearer local-test-token");
    });

    it("clears invalid credentials and redirects to login on unauthorized responses", async () => {
        const removeItem = vi.fn();
        const assign = vi.fn();
        vi.stubGlobal("localStorage", {
            getItem: vi.fn(() => "expired-token"),
            removeItem
        });
        vi.stubGlobal("window", { location: { assign } });

        const adapter = async (config) => {
            throw Object.assign(new Error("Unauthorized"), {
                config,
                response: {
                    status: 401,
                    config,
                    data: { message: "Unauthorized" }
                }
            });
        };

        await expect(api.get("/students", { adapter })).rejects.toThrow("Unauthorized");
        expect(removeItem).toHaveBeenCalledWith("token");
        expect(assign).toHaveBeenCalledWith("/");
    });
});
