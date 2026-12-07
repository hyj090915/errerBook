import { useEffect, useState } from 'react';

type Resource<T> =
  | { status: 'loading' }
  | { status: 'ready'; data: T }
  | { status: 'failed' };

export function useResource<T>(load: (signal: AbortSignal) => Promise<T>) {
  const [attempt, setAttempt] = useState(0);
  const [result, setResult] = useState<{
    load: typeof load;
    attempt: number;
    resource: Resource<T>;
  }>();

  useEffect(() => {
    const controller = new AbortController();

    load(controller.signal).then(
      (data) => {
        if (!controller.signal.aborted) {
          setResult({ load, attempt, resource: { status: 'ready', data } });
        }
      },
      () => {
        if (!controller.signal.aborted) {
          setResult({ load, attempt, resource: { status: 'failed' } });
        }
      },
    );

    return () => controller.abort();
  }, [load, attempt]);

  const resource: Resource<T> =
    result?.load === load && result.attempt === attempt ? result.resource : { status: 'loading' };

  return { ...resource, retry: () => setAttempt((previous) => previous + 1) };
}
