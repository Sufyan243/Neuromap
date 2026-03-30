package services;

import org.opencv.core.*;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.opencv.videoio.VideoCapture;
import org.opencv.dnn.Dnn;
import org.opencv.dnn.Net;
import org.opencv.videoio.Videoio;

import java.util.function.Consumer;
import java.util.List;
import java.util.Arrays;

public class WebcamFeedService {

    private VideoCapture capture;
    private boolean running;
    private Thread thread;
    private CascadeClassifier faceDetector;
    private Net emotionNet;

    private static final List<String> EXPRESSIONS = Arrays.asList(
        "neutral", "happiness", "surprise", "sadness", "anger", "disgust", "fear", "contempt"
    );

    public void start(Consumer<String> onExpressionDetected) {
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);

        faceDetector = new CascadeClassifier("resources/haarcascade_frontalface_default.xml");
        if (faceDetector.empty()) {
            System.err.println("❌ Haar cascade not loaded. Check path.");
            return;
        }

        emotionNet = Dnn.readNetFromONNX("resources/emotion-ferplus-8.onnx");
        if (emotionNet.empty()) {
            System.err.println("❌ Emotion model not loaded. Check ONNX path.");
            return;
        }

        capture = new VideoCapture(0, Videoio.CAP_DSHOW); // Windows-friendly capture
        if (!capture.isOpened()) {
            System.err.println("❌ Cannot open webcam.");
            return;
        }

        running = true;
        thread = new Thread(() -> {
            Mat frame = new Mat();
            Mat rgbFrame = new Mat();
            Mat gray = new Mat();
            MatOfRect faces = new MatOfRect();

            while (running) {
                if (!capture.read(frame) || frame.empty()) continue;

                Imgproc.cvtColor(frame, rgbFrame, Imgproc.COLOR_BGR2RGB);
                Imgproc.cvtColor(frame, gray, Imgproc.COLOR_BGR2GRAY);
                faceDetector.detectMultiScale(gray, faces);

                for (Rect face : faces.toArray()) {
                    Mat faceROI = new Mat(gray, face);
                    Imgproc.equalizeHist(faceROI, faceROI); // Improve contrast

                    Imgproc.resize(faceROI, faceROI, new Size(64, 64));
                    faceROI.convertTo(faceROI, CvType.CV_32F, 1.0 / 255.0);

                    Mat blob = Dnn.blobFromImage(
                        faceROI,
                        1.0,
                        new Size(64, 64),
                        new Scalar(0),
                        false,
                        true // Channels first
                    );

                    emotionNet.setInput(blob);
                    Mat result = emotionNet.forward();

                    float[] scores = new float[(int) result.total()];
                    result.get(0, 0, scores);
                    System.out.println("Expression scores: " + Arrays.toString(scores));

                    // Softmax with numerical stability
                    float maxScore = scores[0];
                    for (int i = 1; i < scores.length; i++) {
                        if (scores[i] > maxScore) maxScore = scores[i];
                    }

                    double[] expScores = new double[scores.length];
                    double sum = 0.0;
                    for (int i = 0; i < scores.length; i++) {
                        expScores[i] = Math.exp(scores[i] - maxScore);
                        sum += expScores[i];
                    }

                    double[] softmax = new double[scores.length];
                    for (int i = 0; i < scores.length; i++) {
                        softmax[i] = expScores[i] / sum;
                    }

                    // Find top 2 predictions
                    int maxIndex = 0, secondIndex = 1;
                    for (int i = 1; i < softmax.length; i++) {
                        if (softmax[i] > softmax[maxIndex]) {
                            secondIndex = maxIndex;
                            maxIndex = i;
                        } else if (i != maxIndex && softmax[i] > softmax[secondIndex]) {
                            secondIndex = i;
                        }
                    }

                    String prediction = EXPRESSIONS.get(maxIndex);
                    if (prediction.equals("neutral") && (softmax[maxIndex] - softmax[secondIndex]) < 0.15) {
                        prediction = EXPRESSIONS.get(secondIndex); // fallback
                    }

                    // Pretty print
                    System.out.println("Softmax probs:");
                    for (int i = 0; i < softmax.length; i++) {
                        System.out.printf("  %-10s: %.3f%n", EXPRESSIONS.get(i), softmax[i]);
                    }

                    System.out.printf("Predicted: %s (Confidence: %.16f)%n", prediction, softmax[maxIndex]);
                    onExpressionDetected.accept(prediction);
                }

                try {
                    Thread.sleep(2000); // throttle
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }

            capture.release();
            frame.release();
            rgbFrame.release();
            gray.release();
        });

        thread.setDaemon(true);
        thread.start();
    }

    public void stop() {
        running = false;
        if (capture != null) capture.release();
        if (thread != null) thread.interrupt();
    }
}
