export interface Category {
  id: number;
  name: string;
}

function isCategoryArray(value: unknown): value is Category[] {
  return (
    Array.isArray(value) &&
    value.every(
      (item) =>
        typeof item === 'object' &&
        item !== null &&
        'id' in item &&
        typeof item.id === 'number' &&
        'name' in item &&
        typeof item.name === 'string'
    )
  );
}
export async function getCategories(): Promise<Category[]> {
        const apiBaseUrl = process.env.EXPO_PUBLIC_API_URL?.trim().replace(/\/+$/, '');

        if (!apiBaseUrl) {
          throw new Error('Set EXPO_PUBLIC_API_URL in .env.local to connect to the API.');
        }

        const response = await fetch(`${apiBaseUrl}/categories`);
        if (!response.ok) {
          throw new Error('Failed to fetch categories.');
        }

        const data = await response.json();
        if (!isCategoryArray(data)) {
          throw new Error('Invalid category data received.');
        }

        return data;
}