package com.azure.speech.tts;
import com.microsoft.cognitiveservices.speech.*;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Scanner;
import java.util.concurrent.ExecutionException;

public class SpeechSynthesis {
    // This example requires environment variables named "SPEECH_KEY" and "ENDPOINT"
    //private static String speechKey = "";
    // private static String endpoint = "wss://eastus.tts.speech.microsoft.com";
    private static String endpoint = "ws://52.177.12.53:5000/";

    public static void main(String[] args) throws InterruptedException, ExecutionException, URISyntaxException {
        //SpeechConfig speechConfig = SpeechConfig.fromEndpoint(new URI(endpoint),speechKey);
        //SpeechConfig speechConfig = SpeechConfig.fromEndpoint(new URI(endpoint),speechKey);
        SpeechConfig speechConfig = SpeechConfig.fromHost(new URI(endpoint));

        speechConfig.setSpeechSynthesisVoiceName("zh-CN-XiaoxiaoNeural"); 

        SpeechSynthesizer speechSynthesizer = new SpeechSynthesizer(speechConfig);

        // Get text from the console and synthesize to the default speaker.
        System.out.println("Enter some text that you want to speak >");
        Scanner scanner = new Scanner(System.in);
        String text = scanner.nextLine();
        if (text.isEmpty())
        {
            speechSynthesizer.close();
            scanner.close();
            return;
        }

        SpeechSynthesisResult speechSynthesisResult = speechSynthesizer.SpeakTextAsync(text).get();

        if (speechSynthesisResult.getReason() == ResultReason.SynthesizingAudioCompleted) {
            System.out.println("Speech synthesized to speaker for text [" + text + "]");
        }
        else if (speechSynthesisResult.getReason() == ResultReason.Canceled) {
            SpeechSynthesisCancellationDetails cancellation = SpeechSynthesisCancellationDetails.fromResult(speechSynthesisResult);
            System.out.println("CANCELED: Reason=" + cancellation.getReason());

            if (cancellation.getReason() == CancellationReason.Error) {
                System.out.println("CANCELED: ErrorCode=" + cancellation.getErrorCode());
                System.out.println("CANCELED: ErrorDetails=" + cancellation.getErrorDetails());
                System.out.println("CANCELED: Did you set the speech resource key and endpoint values?");
            }
        }

        speechSynthesizer.close();
        scanner.close();
        System.exit(0);
    }
}