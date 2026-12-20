import client from "./client";
import { ApiEndpoints } from "./endpoints";

export interface speakerRatio {
    counselorRatio: number;
    clientRatio: number;
    recommendedRatio: string;
}

export interface speechActRatio {
    closedQuestion: number;
    openQuestion: number;
    simpleReflection: number;
    complexReflection: number;
    information: number;
    affirmation: number;
    reflectionQuestionRatio: number | null;
}

export interface resistance {
    count: number;
    counselorResponseDistribution: Array<{
        responseType: string;
        ratio: number;
    }>;
}

export interface timeline {
    spokenAt: number;
    markerType: string;
}

export interface aiNarrative {
    speakerRatioComment: string;
    speechActComment: string;
    resistanceComment: string;
    timelineComment: string;
}

export interface ViewReportResponse {
    success: boolean,
    message: string,
	data: {
		nickname: string;
        counselNo: number;
        sessionRound: number;
        clientName: string;
        duration: number;
        speakerRatio: speakerRatio;
        speechActRatio: speechActRatio;
        resistance: resistance;
        timeline: Array<timeline>;
        aiNarrative: aiNarrative;
        createdAt: string;
	}
}

export const viewReport = async (reportId: number): Promise<ViewReportResponse> => {
    const response = await client.get<ViewReportResponse>(ApiEndpoints.viewReport(reportId));
    return response.data;
}