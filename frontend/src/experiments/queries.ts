import {
  useInfiniteQuery,
  useMutation,
  useQuery,
  useQueryClient,
  type InfiniteData,
  type UseInfiniteQueryResult,
  type UseMutationResult,
  type UseQueryResult,
} from '@tanstack/react-query';
import { api, ApiError } from '../api/client';
import type {
  DesignRejectedProblem,
  ExperimentPage,
  ExperimentRequest,
  ExperimentResponse,
  SequenceAnalysis,
} from '../api/types';

/** Cache keys: everything about experiments starts with 'experiments', so one call can invalidate it all. */
export const experimentKeys = {
  all: ['experiments'] as const,
  list: () => [...experimentKeys.all, 'list'] as const,
  detail: (id: number) => [...experimentKeys.all, 'detail', id] as const,
};

export const PAGE_SIZE = 20;

/** Turns an openapi-fetch result into its data, or throws an ApiError carrying the problem body. */
function unwrap<T>(result: { data?: T; error?: unknown; response: Response }): T {
  if (!result.response.ok || result.data === undefined) {
    throw new ApiError(result.response.status, result.error);
  }
  return result.data;
}

export function useExperiments(): UseInfiniteQueryResult<InfiniteData<ExperimentPage>> {
  return useInfiniteQuery({
    queryKey: experimentKeys.list(),
    queryFn: async ({ pageParam }) =>
      unwrap(
        await api.GET('/api/experiments', {
          params: { query: { cursor: pageParam, limit: PAGE_SIZE } },
        }),
      ),
    initialPageParam: undefined as number | undefined,
    getNextPageParam: (lastPage) => lastPage.nextCursor ?? undefined,
  });
}

export function useExperiment(id: number): UseQueryResult<ExperimentResponse> {
  return useQuery({
    queryKey: experimentKeys.detail(id),
    queryFn: async () =>
      unwrap(await api.GET('/api/experiments/{id}', { params: { path: { id } } })),
  });
}

export function useCreateExperiment(): UseMutationResult<
  ExperimentResponse,
  ApiError,
  ExperimentRequest
> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: async (request) => unwrap(await api.POST('/api/experiments', { body: request })),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: experimentKeys.list() });
    },
  });
}

export function useValidateSequences(): UseMutationResult<SequenceAnalysis, ApiError, string[]> {
  return useMutation({
    mutationFn: async (sequences) =>
      unwrap(await api.POST('/api/experiments/validate', { body: { sequences } })),
  });
}

export function useDeleteExperiment(): UseMutationResult<undefined, ApiError, number> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: async (id) => {
      const { response, error } = await api.DELETE('/api/experiments/{id}', {
        params: { path: { id } },
      });
      if (!response.ok) {
        throw new ApiError(response.status, error);
      }
      return undefined;
    },
    onSuccess: async (_, id) => {
      queryClient.removeQueries({ queryKey: experimentKeys.detail(id) });
      await queryClient.invalidateQueries({ queryKey: experimentKeys.list() });
    },
  });
}

/** True when the backend rejected the design (422) and sent back the violations. */
export function isDesignRejected(error: unknown): error is ApiError<DesignRejectedProblem> {
  return error instanceof ApiError && error.status === 422;
}
