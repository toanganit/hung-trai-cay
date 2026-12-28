using UnityEditor;
using UnityEditor.Build.Reporting;
using UnityEngine;

// Build APK Android tu dong lenh batchmode, khong can mo giao dien Unity:
// Unity.exe -batchmode -quit -projectPath <duong dan> -executeMethod BuildScript.BuildAndroid
public static class BuildScript
{
    public static void BuildAndroid()
    {
        PlayerSettings.productName = "Hung Trai Cay";
        PlayerSettings.companyName = "Truong Cong Huy";
        PlayerSettings.SetApplicationIdentifier(
            BuildTargetGroup.Android, "com.truongconghuy.catchfruit");
        PlayerSettings.defaultInterfaceOrientation = UIOrientation.Portrait;
        EditorUserBuildSettings.buildAppBundle = false;
        string[] scenes = { "Assets/Scenes/Main.unity" };
        BuildPlayerOptions options = new BuildPlayerOptions
        {
            scenes = scenes,
            locationPathName = "Builds/Hung-Trai-Cay.apk",
            target = BuildTarget.Android,
            options = BuildOptions.None
        };
        BuildReport report = BuildPipeline.BuildPlayer(options);
        if (report.summary.result == BuildResult.Succeeded)
            Debug.Log("BUILD OK: " + report.summary.outputPath);
        else
            Debug.LogError("BUILD FAILED: " + report.summary.result);
        EditorApplication.Exit(
            report.summary.result == BuildResult.Succeeded ? 0 : 1);
    }
}
