import { ApiEndpoints } from "./endpoints";
import client from "./client";

export interface ViewTranscriptResponse {
    success: boolean,
    message: string,
	data: {
		nickname : string;
        counselNo:number;
        sessionRound: number;
		clientName : string;
        duration: number;
		messages : Array<
        {
            messageId : number;
            speaker : string;
            spokenAt: number;
            notableCue: string | null;
            content : string;
            highlights : Array<
            {
                highlightId: number;
                color: string;
                startIndex: number;
                endIndex: number;
            }>
        }>
        createdAt: string;
	}
}

export const viewTranscript = async (transcriptId: number): Promise<ViewTranscriptResponse> => {
    const response = await client.get<ViewTranscriptResponse>(ApiEndpoints.viewTranscript(transcriptId));
    return response.data;
}

export interface AddHighlightRequest{
    messageId: number;
    color: string;
    startIndex: number;
    endIndex: number;
}

export interface AddHighlightResponse{
    success: boolean;
	message: string;
	data: {
        highlightId: number;
    }
}

export const addHighlight = async (transcriptId: number, request: AddHighlightRequest): Promise<AddHighlightResponse> => {
    const response = await client.post<AddHighlightResponse>(ApiEndpoints.addHighlight(transcriptId), request);
    return response.data;
};

export interface DeleteHighlightResponse{
    success: boolean;
	message: string;
	data: null;
}

export const deleteHighlight = async (highlightId: number): Promise<DeleteHighlightResponse> => {
    const response = await client.delete<DeleteHighlightResponse>(ApiEndpoints.deleteHighlight(highlightId));
    return response.data;
};