package b4a.example;


import anywheresoftware.b4a.B4AMenuItem;
import android.app.Activity;
import android.os.Bundle;
import anywheresoftware.b4a.BA;
import anywheresoftware.b4a.BALayout;
import anywheresoftware.b4a.B4AActivity;
import anywheresoftware.b4a.ObjectWrapper;
import anywheresoftware.b4a.objects.ActivityWrapper;
import java.lang.reflect.InvocationTargetException;
import anywheresoftware.b4a.B4AUncaughtException;
import anywheresoftware.b4a.debug.*;
import java.lang.ref.WeakReference;

public class main extends Activity implements B4AActivity{
	public static main mostCurrent;
	static boolean afterFirstLayout;
	static boolean isFirst = true;
    private static boolean processGlobalsRun = false;
	BALayout layout;
	public static BA processBA;
	BA activityBA;
    ActivityWrapper _activity;
    java.util.ArrayList<B4AMenuItem> menuItems;
	public static final boolean fullScreen = true;
	public static final boolean includeTitle = true;
    public static WeakReference<Activity> previousOne;
    public static boolean dontPause;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
        mostCurrent = this;
		if (processBA == null) {
			processBA = new BA(this.getApplicationContext(), null, null, "b4a.example", "b4a.example.main");
			processBA.loadHtSubs(this.getClass());
	        float deviceScale = getApplicationContext().getResources().getDisplayMetrics().density;
	        BALayout.setDeviceScale(deviceScale);
            
		}
		else if (previousOne != null) {
			Activity p = previousOne.get();
			if (p != null && p != this) {
                BA.LogInfo("Killing previous instance (main).");
				p.finish();
			}
		}
        processBA.setActivityPaused(true);
        processBA.runHook("oncreate", this, null);
		if (!includeTitle) {
        	this.getWindow().requestFeature(android.view.Window.FEATURE_NO_TITLE);
        }
        if (fullScreen) {
        	getWindow().setFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN,   
        			android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
		
        processBA.sharedProcessBA.activityBA = null;
		layout = new BALayout(this);
		setContentView(layout);
		afterFirstLayout = false;
        WaitForLayout wl = new WaitForLayout();
        if (anywheresoftware.b4a.objects.ServiceHelper.StarterHelper.startFromActivity(this, processBA, wl, true))
		    BA.handler.postDelayed(wl, 5);

	}
	static class WaitForLayout implements Runnable {
		public void run() {
			if (afterFirstLayout)
				return;
			if (mostCurrent == null)
				return;
            
			if (mostCurrent.layout.getWidth() == 0) {
				BA.handler.postDelayed(this, 5);
				return;
			}
			mostCurrent.layout.getLayoutParams().height = mostCurrent.layout.getHeight();
			mostCurrent.layout.getLayoutParams().width = mostCurrent.layout.getWidth();
			afterFirstLayout = true;
			mostCurrent.afterFirstLayout();
		}
	}
	private void afterFirstLayout() {
        if (this != mostCurrent)
			return;
		activityBA = new BA(this, layout, processBA, "b4a.example", "b4a.example.main");
        
        processBA.sharedProcessBA.activityBA = new java.lang.ref.WeakReference<BA>(activityBA);
        anywheresoftware.b4a.objects.ViewWrapper.lastId = 0;
        _activity = new ActivityWrapper(activityBA, "activity");
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        if (BA.isShellModeRuntimeCheck(processBA)) {
			if (isFirst)
				processBA.raiseEvent2(null, true, "SHELL", false);
			processBA.raiseEvent2(null, true, "CREATE", true, "b4a.example.main", processBA, activityBA, _activity, anywheresoftware.b4a.keywords.Common.Density, mostCurrent);
			_activity.reinitializeForShell(activityBA, "activity");
		}
        initializeProcessGlobals();		
        initializeGlobals();
        
        BA.LogInfo("** Activity (main) Create " + (isFirst ? "(first time)" : "") + " **");
        processBA.raiseEvent2(null, true, "activity_create", false, isFirst);
		isFirst = false;
		if (this != mostCurrent)
			return;
        processBA.setActivityPaused(false);
        BA.LogInfo("** Activity (main) Resume **");
        processBA.raiseEvent(null, "activity_resume");
        if (android.os.Build.VERSION.SDK_INT >= 11) {
			try {
				android.app.Activity.class.getMethod("invalidateOptionsMenu").invoke(this,(Object[]) null);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

	}
	public void addMenuItem(B4AMenuItem item) {
		if (menuItems == null)
			menuItems = new java.util.ArrayList<B4AMenuItem>();
		menuItems.add(item);
	}
	@Override
	public boolean onCreateOptionsMenu(android.view.Menu menu) {
		super.onCreateOptionsMenu(menu);
        try {
            if (processBA.subExists("activity_actionbarhomeclick")) {
                Class.forName("android.app.ActionBar").getMethod("setHomeButtonEnabled", boolean.class).invoke(
                    getClass().getMethod("getActionBar").invoke(this), true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (processBA.runHook("oncreateoptionsmenu", this, new Object[] {menu}))
            return true;
		if (menuItems == null)
			return false;
		for (B4AMenuItem bmi : menuItems) {
			android.view.MenuItem mi = menu.add(bmi.title);
			if (bmi.drawable != null)
				mi.setIcon(bmi.drawable);
            if (android.os.Build.VERSION.SDK_INT >= 11) {
				try {
                    if (bmi.addToBar) {
				        android.view.MenuItem.class.getMethod("setShowAsAction", int.class).invoke(mi, 1);
                    }
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			mi.setOnMenuItemClickListener(new B4AMenuItemsClickListener(bmi.eventName.toLowerCase(BA.cul)));
		}
        
		return true;
	}   
 @Override
 public boolean onOptionsItemSelected(android.view.MenuItem item) {
    if (item.getItemId() == 16908332) {
        processBA.raiseEvent(null, "activity_actionbarhomeclick");
        return true;
    }
    else
        return super.onOptionsItemSelected(item); 
}
@Override
 public boolean onPrepareOptionsMenu(android.view.Menu menu) {
    super.onPrepareOptionsMenu(menu);
    processBA.runHook("onprepareoptionsmenu", this, new Object[] {menu});
    return true;
    
 }
 protected void onStart() {
    super.onStart();
    processBA.runHook("onstart", this, null);
}
 protected void onStop() {
    super.onStop();
    processBA.runHook("onstop", this, null);
}
    public void onWindowFocusChanged(boolean hasFocus) {
       super.onWindowFocusChanged(hasFocus);
       if (processBA.subExists("activity_windowfocuschanged"))
           processBA.raiseEvent2(null, true, "activity_windowfocuschanged", false, hasFocus);
    }
	private class B4AMenuItemsClickListener implements android.view.MenuItem.OnMenuItemClickListener {
		private final String eventName;
		public B4AMenuItemsClickListener(String eventName) {
			this.eventName = eventName;
		}
		public boolean onMenuItemClick(android.view.MenuItem item) {
			processBA.raiseEventFromUI(item.getTitle(), eventName + "_click");
			return true;
		}
	}
    public static Class<?> getObject() {
		return main.class;
	}
    private Boolean onKeySubExist = null;
    private Boolean onKeyUpSubExist = null;
	@Override
	public boolean onKeyDown(int keyCode, android.view.KeyEvent event) {
        if (processBA.runHook("onkeydown", this, new Object[] {keyCode, event}))
            return true;
		if (onKeySubExist == null)
			onKeySubExist = processBA.subExists("activity_keypress");
		if (onKeySubExist) {
			if (keyCode == anywheresoftware.b4a.keywords.constants.KeyCodes.KEYCODE_BACK &&
					android.os.Build.VERSION.SDK_INT >= 18) {
				HandleKeyDelayed hk = new HandleKeyDelayed();
				hk.kc = keyCode;
				BA.handler.post(hk);
				return true;
			}
			else {
				boolean res = new HandleKeyDelayed().runDirectly(keyCode);
				if (res)
					return true;
			}
		}
		return super.onKeyDown(keyCode, event);
	}
	private class HandleKeyDelayed implements Runnable {
		int kc;
		public void run() {
			runDirectly(kc);
		}
		public boolean runDirectly(int keyCode) {
			Boolean res =  (Boolean)processBA.raiseEvent2(_activity, false, "activity_keypress", false, keyCode);
			if (res == null || res == true) {
                return true;
            }
            else if (keyCode == anywheresoftware.b4a.keywords.constants.KeyCodes.KEYCODE_BACK) {
				finish();
				return true;
			}
            return false;
		}
		
	}
    @Override
	public boolean onKeyUp(int keyCode, android.view.KeyEvent event) {
        if (processBA.runHook("onkeyup", this, new Object[] {keyCode, event}))
            return true;
		if (onKeyUpSubExist == null)
			onKeyUpSubExist = processBA.subExists("activity_keyup");
		if (onKeyUpSubExist) {
			Boolean res =  (Boolean)processBA.raiseEvent2(_activity, false, "activity_keyup", false, keyCode);
			if (res == null || res == true)
				return true;
		}
		return super.onKeyUp(keyCode, event);
	}
	@Override
	public void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);
		this.setIntent(intent);
        processBA.runHook("onnewintent", this, new Object[] {intent});
	}
    @Override 
	public void onPause() {
		super.onPause();
        if (_activity == null)
            return;
        if (this != mostCurrent)
			return;
		anywheresoftware.b4a.Msgbox.dismiss(true);
        if (!dontPause)
            BA.LogInfo("** Activity (main) Pause, UserClosed = " + activityBA.activity.isFinishing() + " **");
        else
            BA.LogInfo("** Activity (main) Pause event (activity is not paused). **");
        if (mostCurrent != null)
            processBA.raiseEvent2(_activity, true, "activity_pause", false, activityBA.activity.isFinishing());		
        if (!dontPause) {
            processBA.setActivityPaused(true);
            mostCurrent = null;
        }

        if (!activityBA.activity.isFinishing())
			previousOne = new WeakReference<Activity>(this);
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        processBA.runHook("onpause", this, null);
	}

	@Override
	public void onDestroy() {
        super.onDestroy();
		previousOne = null;
        processBA.runHook("ondestroy", this, null);
	}
    @Override 
	public void onResume() {
		super.onResume();
        mostCurrent = this;
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        if (activityBA != null) { //will be null during activity create (which waits for AfterLayout).
        	ResumeMessage rm = new ResumeMessage(mostCurrent);
        	BA.handler.post(rm);
        }
        processBA.runHook("onresume", this, null);
	}
    private static class ResumeMessage implements Runnable {
    	private final WeakReference<Activity> activity;
    	public ResumeMessage(Activity activity) {
    		this.activity = new WeakReference<Activity>(activity);
    	}
		public void run() {
            main mc = mostCurrent;
			if (mc == null || mc != activity.get())
				return;
			processBA.setActivityPaused(false);
            BA.LogInfo("** Activity (main) Resume **");
            if (mc != mostCurrent)
                return;
		    processBA.raiseEvent(mc._activity, "activity_resume", (Object[])null);
		}
    }
	@Override
	protected void onActivityResult(int requestCode, int resultCode,
	      android.content.Intent data) {
		processBA.onActivityResult(requestCode, resultCode, data);
        processBA.runHook("onactivityresult", this, new Object[] {requestCode, resultCode});
	}
	private static void initializeGlobals() {
		processBA.raiseEvent2(null, true, "globals", false, (Object[])null);
	}
    public void onRequestPermissionsResult(int requestCode,
        String permissions[], int[] grantResults) {
        for (int i = 0;i < permissions.length;i++) {
            Object[] o = new Object[] {permissions[i], grantResults[i] == 0};
            processBA.raiseEventFromDifferentThread(null,null, 0, "activity_permissionresult", true, o);
        }
            
    }

public anywheresoftware.b4a.keywords.Common __c = null;
public static int _nf = 0;
public b4a.example.xgboostshapmodel _model = null;
public static boolean _modelready = false;
public anywheresoftware.b4a.objects.ScrollViewWrapper _sv = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbltitle = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblstatus = null;
public anywheresoftware.b4a.objects.LabelWrapper _lblresult = null;
public anywheresoftware.b4a.objects.LabelWrapper _lbldetails = null;
public anywheresoftware.b4a.objects.ButtonWrapper _btnpredict = null;
public anywheresoftware.b4a.objects.SeekBarWrapper[] _sliders = null;
public anywheresoftware.b4a.objects.LabelWrapper[] _valuelabels = null;
public static String[] _featurelabels = null;
public static double[] _minvalues = null;
public static double[] _maxvalues = null;
public static int[] _scales = null;
public static int[] _minticks = null;
public static double[] _currentvalues = null;
public anywheresoftware.b4a.objects.PanelWrapper _chartpanel = null;
public anywheresoftware.b4a.objects.drawable.CanvasWrapper _shapcanvas = null;
public static double[] _shapvalues = null;
public b4a.example.xgboostshapmodel _shapmodel = null;

public static boolean isAnyActivityVisible() {
    boolean vis = false;
vis = vis | (main.mostCurrent != null);
return vis;}
public static String  _activity_create(boolean _firsttime) throws Exception{
 //BA.debugLineNum = 58;BA.debugLine="Sub Activity_Create(FirstTime As Boolean)";
 //BA.debugLineNum = 60;BA.debugLine="SHAPModel.Initialize";
mostCurrent._shapmodel._initialize /*String*/ (processBA);
 //BA.debugLineNum = 62;BA.debugLine="If SHAPModel.LoadModel Then";
if (mostCurrent._shapmodel._loadmodel /*boolean*/ ()) { 
 //BA.debugLineNum = 63;BA.debugLine="Log(\"XGBoost model loaded successfully.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("4131077","XGBoost model loaded successfully.",0);
 //BA.debugLineNum = 64;BA.debugLine="RunSHAPValidation20";
_runshapvalidation20();
 }else {
 //BA.debugLineNum = 66;BA.debugLine="Log(\"ERROR: Model loading failed.\")";
anywheresoftware.b4a.keywords.Common.LogImpl("4131080","ERROR: Model loading failed.",0);
 };
 //BA.debugLineNum = 72;BA.debugLine="Activity.Color = Colors.White";
mostCurrent._activity.setColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 73;BA.debugLine="Activity.Title = \"Crop AI\"";
mostCurrent._activity.setTitle(BA.ObjectToCharSequence("Crop AI"));
 //BA.debugLineNum = 75;BA.debugLine="InitializeFeatureNames";
_initializefeaturenames();
 //BA.debugLineNum = 76;BA.debugLine="InitializeFeatureRanges";
_initializefeatureranges();
 //BA.debugLineNum = 77;BA.debugLine="CreateInterface";
_createinterface();
 //BA.debugLineNum = 79;BA.debugLine="Model.Initialize";
mostCurrent._model._initialize /*String*/ (processBA);
 //BA.debugLineNum = 81;BA.debugLine="LblStatus.Text = \"Loading XGBoost model...\"";
mostCurrent._lblstatus.setText(BA.ObjectToCharSequence("Loading XGBoost model..."));
 //BA.debugLineNum = 83;BA.debugLine="ModelReady = Model.LoadModel";
_modelready = mostCurrent._model._loadmodel /*boolean*/ ();
 //BA.debugLineNum = 85;BA.debugLine="If ModelReady Then";
if (_modelready) { 
 //BA.debugLineNum = 87;BA.debugLine="LblStatus.Text = \"Model loaded successfully.\"";
mostCurrent._lblstatus.setText(BA.ObjectToCharSequence("Model loaded successfully."));
 //BA.debugLineNum = 88;BA.debugLine="LblStatus.TextColor = Colors.RGB(0, 130, 60)";
mostCurrent._lblstatus.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (130),(int) (60)));
 //BA.debugLineNum = 90;BA.debugLine="BtnPredict.Enabled = True";
mostCurrent._btnpredict.setEnabled(anywheresoftware.b4a.keywords.Common.True);
 }else {
 //BA.debugLineNum = 94;BA.debugLine="LblStatus.Text = \"Model loading failed. Check JS";
mostCurrent._lblstatus.setText(BA.ObjectToCharSequence("Model loading failed. Check JSON file."));
 //BA.debugLineNum = 95;BA.debugLine="LblStatus.TextColor = Colors.Red";
mostCurrent._lblstatus.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 //BA.debugLineNum = 97;BA.debugLine="BtnPredict.Enabled = False";
mostCurrent._btnpredict.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 99;BA.debugLine="ToastMessageShow(\"Unable to load the model.\", Tr";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Unable to load the model."),anywheresoftware.b4a.keywords.Common.True);
 };
 //BA.debugLineNum = 103;BA.debugLine="End Sub";
return "";
}
public static String  _activity_pause(boolean _userclosed) throws Exception{
 //BA.debugLineNum = 857;BA.debugLine="Sub Activity_Pause (UserClosed As Boolean)";
 //BA.debugLineNum = 859;BA.debugLine="End Sub";
return "";
}
public static String  _activity_resume() throws Exception{
 //BA.debugLineNum = 852;BA.debugLine="Sub Activity_Resume";
 //BA.debugLineNum = 854;BA.debugLine="End Sub";
return "";
}
public static String  _btnpredict_click() throws Exception{
double[] _x = null;
int _i = 0;
String _report = "";
String _cropname = "";
String _probability = "";
String _basevalue = "";
String _finaloutput = "";
 //BA.debugLineNum = 723;BA.debugLine="Sub BtnPredict_Click";
 //BA.debugLineNum = 725;BA.debugLine="If ModelReady = False Then";
if (_modelready==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 727;BA.debugLine="ToastMessageShow(\"The model is not loaded.\", Tru";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("The model is not loaded."),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 728;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 732;BA.debugLine="Try";
try { //BA.debugLineNum = 736;BA.debugLine="Dim X(NF) As Double";
_x = new double[_nf];
;
 //BA.debugLineNum = 738;BA.debugLine="For i = 0 To NF - 1";
{
final int step7 = 1;
final int limit7 = (int) (_nf-1);
_i = (int) (0) ;
for (;_i <= limit7 ;_i = _i + step7 ) {
 //BA.debugLineNum = 739;BA.debugLine="X(i) = CurrentValues(i)";
_x[_i] = _currentvalues[_i];
 }
};
 //BA.debugLineNum = 742;BA.debugLine="BtnPredict.Enabled = False";
mostCurrent._btnpredict.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 743;BA.debugLine="BtnPredict.Text = \"CALCULATING...\"";
mostCurrent._btnpredict.setText(BA.ObjectToCharSequence("CALCULATING..."));
 //BA.debugLineNum = 745;BA.debugLine="LblResult.Text = \"Calculating prediction and SHA";
mostCurrent._lblresult.setText(BA.ObjectToCharSequence("Calculating prediction and SHAP values..."));
 //BA.debugLineNum = 746;BA.debugLine="LblDetails.Text = \"\"";
mostCurrent._lbldetails.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 750;BA.debugLine="Dim Report As String";
_report = "";
 //BA.debugLineNum = 752;BA.debugLine="Report = Model.PredictAndExplain( _";
_report = mostCurrent._model._predictandexplain /*String*/ (_x[(int) (0)],_x[(int) (1)],_x[(int) (2)],_x[(int) (3)],_x[(int) (4)],_x[(int) (5)],_x[(int) (6)]);
 //BA.debugLineNum = 761;BA.debugLine="Log(\"================================\")";
anywheresoftware.b4a.keywords.Common.LogImpl("4720934","================================",0);
 //BA.debugLineNum = 762;BA.debugLine="Log(\"MODEL REPORT:\")";
anywheresoftware.b4a.keywords.Common.LogImpl("4720935","MODEL REPORT:",0);
 //BA.debugLineNum = 763;BA.debugLine="Log(Report)";
anywheresoftware.b4a.keywords.Common.LogImpl("4720936",_report,0);
 //BA.debugLineNum = 764;BA.debugLine="Log(\"================================\")";
anywheresoftware.b4a.keywords.Common.LogImpl("4720937","================================",0);
 //BA.debugLineNum = 768;BA.debugLine="If Report.StartsWith(\"Prediction error:\") Or _";
if (_report.startsWith("Prediction error:") || _report.startsWith("ERROR:")) { 
 //BA.debugLineNum = 771;BA.debugLine="LblResult.Text = Report";
mostCurrent._lblresult.setText(BA.ObjectToCharSequence(_report));
 //BA.debugLineNum = 773;BA.debugLine="LblStatus.Text = \"Prediction failed.\"";
mostCurrent._lblstatus.setText(BA.ObjectToCharSequence("Prediction failed."));
 //BA.debugLineNum = 774;BA.debugLine="LblStatus.TextColor = Colors.Red";
mostCurrent._lblstatus.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 }else {
 //BA.debugLineNum = 780;BA.debugLine="Dim CropName As String";
_cropname = "";
 //BA.debugLineNum = 781;BA.debugLine="CropName = ExtractReportField(Report, \"PREDICTE";
_cropname = _extractreportfield(_report,"PREDICTED CROP:");
 //BA.debugLineNum = 783;BA.debugLine="Dim Probability As String";
_probability = "";
 //BA.debugLineNum = 784;BA.debugLine="Probability = ExtractReportField(Report, \"PROBA";
_probability = _extractreportfield(_report,"PROBABILITY:");
 //BA.debugLineNum = 786;BA.debugLine="Dim BaseValue As String";
_basevalue = "";
 //BA.debugLineNum = 787;BA.debugLine="BaseValue = ExtractReportField(Report, \"BASE VA";
_basevalue = _extractreportfield(_report,"BASE VALUE:");
 //BA.debugLineNum = 789;BA.debugLine="Dim FinalOutput As String";
_finaloutput = "";
 //BA.debugLineNum = 790;BA.debugLine="FinalOutput = ExtractReportField(Report, \"FINAL";
_finaloutput = _extractreportfield(_report,"FINAL RAW OUTPUT:");
 //BA.debugLineNum = 794;BA.debugLine="If ParseSHAPValues(Report) = False Then";
if (_parseshapvalues(_report)==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 796;BA.debugLine="LblResult.Text = \"SHAP extraction failed.\"";
mostCurrent._lblresult.setText(BA.ObjectToCharSequence("SHAP extraction failed."));
 //BA.debugLineNum = 798;BA.debugLine="LblDetails.Text = _                     \"Expec";
mostCurrent._lbldetails.setText(BA.ObjectToCharSequence("Expected 7 SHAP values but found fewer."+anywheresoftware.b4a.keywords.Common.CRLF+"Check the Log output for the model report."));
 //BA.debugLineNum = 802;BA.debugLine="LblStatus.Text = \"SHAP parsing failed.\"";
mostCurrent._lblstatus.setText(BA.ObjectToCharSequence("SHAP parsing failed."));
 //BA.debugLineNum = 803;BA.debugLine="LblStatus.TextColor = Colors.Red";
mostCurrent._lblstatus.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 }else {
 //BA.debugLineNum = 809;BA.debugLine="LblResult.Text = _                     \"RECOMM";
mostCurrent._lblresult.setText(BA.ObjectToCharSequence("RECOMMENDED CROP: "+_cropname+anywheresoftware.b4a.keywords.Common.CRLF+"PROBABILITY: "+_probability));
 //BA.debugLineNum = 815;BA.debugLine="LblDetails.Text = _                     \"BASE";
mostCurrent._lbldetails.setText(BA.ObjectToCharSequence("BASE VALUE: "+_basevalue+anywheresoftware.b4a.keywords.Common.CRLF+"FINAL RAW OUTPUT: "+_finaloutput));
 //BA.debugLineNum = 821;BA.debugLine="DrawSHAPChart";
_drawshapchart();
 //BA.debugLineNum = 823;BA.debugLine="LblStatus.Text = \"Prediction completed success";
mostCurrent._lblstatus.setText(BA.ObjectToCharSequence("Prediction completed successfully."));
 //BA.debugLineNum = 824;BA.debugLine="LblStatus.TextColor = Colors.RGB(0, 130, 60)";
mostCurrent._lblstatus.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (130),(int) (60)));
 };
 };
 } 
       catch (Exception e47) {
			processBA.setLastException(e47); //BA.debugLineNum = 832;BA.debugLine="LblResult.Text = _             \"Application erro";
mostCurrent._lblresult.setText(BA.ObjectToCharSequence("Application error: "+anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage()));
 //BA.debugLineNum = 835;BA.debugLine="LblStatus.Text = \"An error occurred.\"";
mostCurrent._lblstatus.setText(BA.ObjectToCharSequence("An error occurred."));
 //BA.debugLineNum = 836;BA.debugLine="LblStatus.TextColor = Colors.Red";
mostCurrent._lblstatus.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Red);
 //BA.debugLineNum = 838;BA.debugLine="Log(LastException)";
anywheresoftware.b4a.keywords.Common.LogImpl("4721011",BA.ObjectToString(anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA)),0);
 };
 //BA.debugLineNum = 842;BA.debugLine="BtnPredict.Text = \"PREDICT AND EXPLAIN\"";
mostCurrent._btnpredict.setText(BA.ObjectToCharSequence("PREDICT AND EXPLAIN"));
 //BA.debugLineNum = 843;BA.debugLine="BtnPredict.Enabled = ModelReady";
mostCurrent._btnpredict.setEnabled(_modelready);
 //BA.debugLineNum = 845;BA.debugLine="End Sub";
return "";
}
public static String  _createinterface() throws Exception{
int _y = 0;
int _w = 0;
anywheresoftware.b4a.objects.LabelWrapper _sectiontitle = null;
int _i = 0;
anywheresoftware.b4a.objects.LabelWrapper _l = null;
anywheresoftware.b4a.objects.LabelWrapper _vl = null;
anywheresoftware.b4a.objects.SeekBarWrapper _sb = null;
int _maxtick = 0;
int _initialtick = 0;
anywheresoftware.b4a.objects.LabelWrapper _resulttitle = null;
anywheresoftware.b4a.objects.LabelWrapper _charttitle = null;
anywheresoftware.b4a.objects.LabelWrapper _legend = null;
 //BA.debugLineNum = 165;BA.debugLine="Sub CreateInterface";
 //BA.debugLineNum = 167;BA.debugLine="SV.Initialize(Activity.Height)";
mostCurrent._sv.Initialize(mostCurrent.activityBA,mostCurrent._activity.getHeight());
 //BA.debugLineNum = 168;BA.debugLine="Activity.AddView(SV, 0, 0, Activity.Width, Activi";
mostCurrent._activity.AddView((android.view.View)(mostCurrent._sv.getObject()),(int) (0),(int) (0),mostCurrent._activity.getWidth(),mostCurrent._activity.getHeight());
 //BA.debugLineNum = 170;BA.debugLine="Dim Y As Int = DipToCurrent(12)";
_y = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12));
 //BA.debugLineNum = 171;BA.debugLine="Dim W As Int = SV.Width";
_w = mostCurrent._sv.getWidth();
 //BA.debugLineNum = 175;BA.debugLine="LblTitle.Initialize(\"\")";
mostCurrent._lbltitle.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 176;BA.debugLine="LblTitle.Text = \"CROP RECOMMENDATION\"";
mostCurrent._lbltitle.setText(BA.ObjectToCharSequence("CROP RECOMMENDATION"));
 //BA.debugLineNum = 177;BA.debugLine="LblTitle.TextSize = 21";
mostCurrent._lbltitle.setTextSize((float) (21));
 //BA.debugLineNum = 178;BA.debugLine="LblTitle.TextColor = Colors.RGB(25, 70, 120)";
mostCurrent._lbltitle.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (25),(int) (70),(int) (120)));
 //BA.debugLineNum = 179;BA.debugLine="LblTitle.Gravity = Gravity.CENTER";
mostCurrent._lbltitle.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 180;BA.debugLine="LblTitle.Typeface = Typeface.DEFAULT_BOLD";
mostCurrent._lbltitle.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 182;BA.debugLine="SV.Panel.AddView(LblTitle, _         DipToCurrent";
mostCurrent._sv.getPanel().AddView((android.view.View)(mostCurrent._lbltitle.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_y,(int) (_w-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (45)));
 //BA.debugLineNum = 186;BA.debugLine="Y = Y + DipToCurrent(52)";
_y = (int) (_y+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (52)));
 //BA.debugLineNum = 190;BA.debugLine="LblStatus.Initialize(\"\")";
mostCurrent._lblstatus.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 191;BA.debugLine="LblStatus.Text = \"Initializing...\"";
mostCurrent._lblstatus.setText(BA.ObjectToCharSequence("Initializing..."));
 //BA.debugLineNum = 192;BA.debugLine="LblStatus.TextSize = 14";
mostCurrent._lblstatus.setTextSize((float) (14));
 //BA.debugLineNum = 193;BA.debugLine="LblStatus.Gravity = Gravity.CENTER";
mostCurrent._lblstatus.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 194;BA.debugLine="LblStatus.TextColor = Colors.Gray";
mostCurrent._lblstatus.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Gray);
 //BA.debugLineNum = 196;BA.debugLine="SV.Panel.AddView(LblStatus, _         DipToCurren";
mostCurrent._sv.getPanel().AddView((android.view.View)(mostCurrent._lblstatus.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_y,(int) (_w-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30)));
 //BA.debugLineNum = 200;BA.debugLine="Y = Y + DipToCurrent(42)";
_y = (int) (_y+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (42)));
 //BA.debugLineNum = 204;BA.debugLine="Dim SectionTitle As Label";
_sectiontitle = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 205;BA.debugLine="SectionTitle.Initialize(\"\")";
_sectiontitle.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 206;BA.debugLine="SectionTitle.Text = \"ADJUST INPUT FEATURES\"";
_sectiontitle.setText(BA.ObjectToCharSequence("ADJUST INPUT FEATURES"));
 //BA.debugLineNum = 207;BA.debugLine="SectionTitle.TextSize = 16";
_sectiontitle.setTextSize((float) (16));
 //BA.debugLineNum = 208;BA.debugLine="SectionTitle.TextColor = Colors.RGB(30, 80, 130)";
_sectiontitle.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (30),(int) (80),(int) (130)));
 //BA.debugLineNum = 209;BA.debugLine="SectionTitle.Typeface = Typeface.DEFAULT_BOLD";
_sectiontitle.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 211;BA.debugLine="SV.Panel.AddView(SectionTitle, _         DipToCur";
mostCurrent._sv.getPanel().AddView((android.view.View)(_sectiontitle.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15)),_y,(int) (_w-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30)));
 //BA.debugLineNum = 215;BA.debugLine="Y = Y + DipToCurrent(35)";
_y = (int) (_y+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (35)));
 //BA.debugLineNum = 219;BA.debugLine="CurrentValues(0) = 90";
_currentvalues[(int) (0)] = 90;
 //BA.debugLineNum = 220;BA.debugLine="CurrentValues(1) = 42";
_currentvalues[(int) (1)] = 42;
 //BA.debugLineNum = 221;BA.debugLine="CurrentValues(2) = 43";
_currentvalues[(int) (2)] = 43;
 //BA.debugLineNum = 222;BA.debugLine="CurrentValues(3) = 20.8797";
_currentvalues[(int) (3)] = 20.8797;
 //BA.debugLineNum = 223;BA.debugLine="CurrentValues(4) = 82.0029";
_currentvalues[(int) (4)] = 82.0029;
 //BA.debugLineNum = 224;BA.debugLine="CurrentValues(5) = 6.5029";
_currentvalues[(int) (5)] = 6.5029;
 //BA.debugLineNum = 225;BA.debugLine="CurrentValues(6) = 202.9355";
_currentvalues[(int) (6)] = 202.9355;
 //BA.debugLineNum = 229;BA.debugLine="For i = 0 To NF - 1";
{
final int step35 = 1;
final int limit35 = (int) (_nf-1);
_i = (int) (0) ;
for (;_i <= limit35 ;_i = _i + step35 ) {
 //BA.debugLineNum = 231;BA.debugLine="Dim L As Label";
_l = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 232;BA.debugLine="L.Initialize(\"\")";
_l.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 234;BA.debugLine="L.Text = FeatureLabels(i)";
_l.setText(BA.ObjectToCharSequence(mostCurrent._featurelabels[_i]));
 //BA.debugLineNum = 235;BA.debugLine="L.TextSize = 14";
_l.setTextSize((float) (14));
 //BA.debugLineNum = 236;BA.debugLine="L.TextColor = Colors.RGB(35, 45, 60)";
_l.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (35),(int) (45),(int) (60)));
 //BA.debugLineNum = 237;BA.debugLine="L.Gravity = Gravity.CENTER_VERTICAL";
_l.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL);
 //BA.debugLineNum = 238;BA.debugLine="L.Typeface = Typeface.DEFAULT_BOLD";
_l.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 240;BA.debugLine="SV.Panel.AddView(L, _             DipToCurrent(1";
mostCurrent._sv.getPanel().AddView((android.view.View)(_l.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15)),_y,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (190)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (28)));
 //BA.debugLineNum = 244;BA.debugLine="Dim VL As Label";
_vl = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 245;BA.debugLine="VL.Initialize(\"\")";
_vl.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 247;BA.debugLine="VL.TextSize = 14";
_vl.setTextSize((float) (14));
 //BA.debugLineNum = 248;BA.debugLine="VL.TextColor = Colors.RGB(25, 100, 170)";
_vl.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (25),(int) (100),(int) (170)));
 //BA.debugLineNum = 249;BA.debugLine="VL.Gravity = Gravity.CENTER_VERTICAL + Gravity.R";
_vl.setGravity((int) (anywheresoftware.b4a.keywords.Common.Gravity.CENTER_VERTICAL+anywheresoftware.b4a.keywords.Common.Gravity.RIGHT));
 //BA.debugLineNum = 250;BA.debugLine="VL.Typeface = Typeface.DEFAULT_BOLD";
_vl.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 252;BA.debugLine="ValueLabels(i) = VL";
mostCurrent._valuelabels[_i] = _vl;
 //BA.debugLineNum = 254;BA.debugLine="SV.Panel.AddView(VL, _             W - DipToCurr";
mostCurrent._sv.getPanel().AddView((android.view.View)(_vl.getObject()),(int) (_w-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (110))),_y,anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (95)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (28)));
 //BA.debugLineNum = 258;BA.debugLine="Dim SB As SeekBar";
_sb = new anywheresoftware.b4a.objects.SeekBarWrapper();
 //BA.debugLineNum = 259;BA.debugLine="SB.Initialize(\"InputSlider\")";
_sb.Initialize(mostCurrent.activityBA,"InputSlider");
 //BA.debugLineNum = 261;BA.debugLine="SB.Tag = i";
_sb.setTag((Object)(_i));
 //BA.debugLineNum = 263;BA.debugLine="Dim MaxTick As Int";
_maxtick = 0;
 //BA.debugLineNum = 264;BA.debugLine="MaxTick = Round(MaxValues(i) * Scales(i))";
_maxtick = (int) (anywheresoftware.b4a.keywords.Common.Round(_maxvalues[_i]*_scales[_i]));
 //BA.debugLineNum = 266;BA.debugLine="SB.Max = MaxTick - MinTicks(i)";
_sb.setMax((int) (_maxtick-_minticks[_i]));
 //BA.debugLineNum = 268;BA.debugLine="Dim InitialTick As Int";
_initialtick = 0;
 //BA.debugLineNum = 269;BA.debugLine="InitialTick = Round(CurrentValues(i) * Scales(i)";
_initialtick = (int) (anywheresoftware.b4a.keywords.Common.Round(_currentvalues[_i]*_scales[_i]));
 //BA.debugLineNum = 271;BA.debugLine="SB.Value = InitialTick - MinTicks(i)";
_sb.setValue((int) (_initialtick-_minticks[_i]));
 //BA.debugLineNum = 273;BA.debugLine="Sliders(i) = SB";
mostCurrent._sliders[_i] = _sb;
 //BA.debugLineNum = 275;BA.debugLine="SV.Panel.AddView(SB, _             DipToCurrent(";
mostCurrent._sv.getPanel().AddView((android.view.View)(_sb.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12)),(int) (_y+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (28))),(int) (_w-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (24))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (38)));
 //BA.debugLineNum = 281;BA.debugLine="UpdateValueLabel(i)";
_updatevaluelabel(_i);
 //BA.debugLineNum = 283;BA.debugLine="Y = Y + DipToCurrent(75)";
_y = (int) (_y+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (75)));
 }
};
 //BA.debugLineNum = 287;BA.debugLine="Y = Y + DipToCurrent(8)";
_y = (int) (_y+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (8)));
 //BA.debugLineNum = 291;BA.debugLine="BtnPredict.Initialize(\"BtnPredict\")";
mostCurrent._btnpredict.Initialize(mostCurrent.activityBA,"BtnPredict");
 //BA.debugLineNum = 292;BA.debugLine="BtnPredict.Text = \"PREDICT AND EXPLAIN\"";
mostCurrent._btnpredict.setText(BA.ObjectToCharSequence("PREDICT AND EXPLAIN"));
 //BA.debugLineNum = 293;BA.debugLine="BtnPredict.TextSize = 16";
mostCurrent._btnpredict.setTextSize((float) (16));
 //BA.debugLineNum = 294;BA.debugLine="BtnPredict.TextColor = Colors.White";
mostCurrent._btnpredict.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.White);
 //BA.debugLineNum = 295;BA.debugLine="BtnPredict.Color = Colors.RGB(30, 105, 175)";
mostCurrent._btnpredict.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (30),(int) (105),(int) (175)));
 //BA.debugLineNum = 296;BA.debugLine="BtnPredict.Typeface = Typeface.DEFAULT_BOLD";
mostCurrent._btnpredict.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 297;BA.debugLine="BtnPredict.Enabled = False";
mostCurrent._btnpredict.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 299;BA.debugLine="SV.Panel.AddView(BtnPredict, _         DipToCurre";
mostCurrent._sv.getPanel().AddView((android.view.View)(mostCurrent._btnpredict.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15)),_y,(int) (_w-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (52)));
 //BA.debugLineNum = 303;BA.debugLine="Y = Y + DipToCurrent(65)";
_y = (int) (_y+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (65)));
 //BA.debugLineNum = 307;BA.debugLine="Dim ResultTitle As Label";
_resulttitle = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 308;BA.debugLine="ResultTitle.Initialize(\"\")";
_resulttitle.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 310;BA.debugLine="ResultTitle.Text = \"PREDICTION RESULT\"";
_resulttitle.setText(BA.ObjectToCharSequence("PREDICTION RESULT"));
 //BA.debugLineNum = 311;BA.debugLine="ResultTitle.TextSize = 16";
_resulttitle.setTextSize((float) (16));
 //BA.debugLineNum = 312;BA.debugLine="ResultTitle.TextColor = Colors.RGB(30, 80, 130)";
_resulttitle.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (30),(int) (80),(int) (130)));
 //BA.debugLineNum = 313;BA.debugLine="ResultTitle.Typeface = Typeface.DEFAULT_BOLD";
_resulttitle.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 315;BA.debugLine="SV.Panel.AddView(ResultTitle, _         DipToCurr";
mostCurrent._sv.getPanel().AddView((android.view.View)(_resulttitle.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15)),_y,(int) (_w-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30)));
 //BA.debugLineNum = 319;BA.debugLine="Y = Y + DipToCurrent(35)";
_y = (int) (_y+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (35)));
 //BA.debugLineNum = 323;BA.debugLine="LblResult.Initialize(\"\")";
mostCurrent._lblresult.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 324;BA.debugLine="LblResult.Text = \"Adjust the sliders and press Pr";
mostCurrent._lblresult.setText(BA.ObjectToCharSequence("Adjust the sliders and press Predict."));
 //BA.debugLineNum = 325;BA.debugLine="LblResult.TextSize = 15";
mostCurrent._lblresult.setTextSize((float) (15));
 //BA.debugLineNum = 326;BA.debugLine="LblResult.TextColor = Colors.RGB(30, 70, 110)";
mostCurrent._lblresult.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (30),(int) (70),(int) (110)));
 //BA.debugLineNum = 327;BA.debugLine="LblResult.Gravity = Gravity.CENTER";
mostCurrent._lblresult.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 328;BA.debugLine="LblResult.Color = Colors.RGB(235, 243, 250)";
mostCurrent._lblresult.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (235),(int) (243),(int) (250)));
 //BA.debugLineNum = 329;BA.debugLine="LblResult.Typeface = Typeface.DEFAULT_BOLD";
mostCurrent._lblresult.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 331;BA.debugLine="LblResult.Padding = Array As Int( _         DipTo";
mostCurrent._lblresult.setPadding(new int[]{anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (8)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (8))});
 //BA.debugLineNum = 335;BA.debugLine="SV.Panel.AddView(LblResult, _         DipToCurren";
mostCurrent._sv.getPanel().AddView((android.view.View)(mostCurrent._lblresult.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_y,(int) (_w-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (75)));
 //BA.debugLineNum = 339;BA.debugLine="Y = Y + DipToCurrent(85)";
_y = (int) (_y+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (85)));
 //BA.debugLineNum = 343;BA.debugLine="LblDetails.Initialize(\"\")";
mostCurrent._lbldetails.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 344;BA.debugLine="LblDetails.Text = \"\"";
mostCurrent._lbldetails.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 345;BA.debugLine="LblDetails.TextSize = 12";
mostCurrent._lbldetails.setTextSize((float) (12));
 //BA.debugLineNum = 346;BA.debugLine="LblDetails.TextColor = Colors.RGB(70, 80, 95)";
mostCurrent._lbldetails.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (70),(int) (80),(int) (95)));
 //BA.debugLineNum = 347;BA.debugLine="LblDetails.Gravity = Gravity.LEFT";
mostCurrent._lbldetails.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.LEFT);
 //BA.debugLineNum = 348;BA.debugLine="LblDetails.Color = Colors.RGB(248, 250, 253)";
mostCurrent._lbldetails.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (248),(int) (250),(int) (253)));
 //BA.debugLineNum = 350;BA.debugLine="LblDetails.Padding = Array As Int( _         DipT";
mostCurrent._lbldetails.setPadding(new int[]{anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (8)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (8))});
 //BA.debugLineNum = 354;BA.debugLine="SV.Panel.AddView(LblDetails, _         DipToCurre";
mostCurrent._sv.getPanel().AddView((android.view.View)(mostCurrent._lbldetails.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_y,(int) (_w-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (65)));
 //BA.debugLineNum = 358;BA.debugLine="Y = Y + DipToCurrent(75)";
_y = (int) (_y+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (75)));
 //BA.debugLineNum = 362;BA.debugLine="Dim ChartTitle As Label";
_charttitle = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 363;BA.debugLine="ChartTitle.Initialize(\"\")";
_charttitle.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 365;BA.debugLine="ChartTitle.Text = \"SHAP FEATURE CONTRIBUTIONS\"";
_charttitle.setText(BA.ObjectToCharSequence("SHAP FEATURE CONTRIBUTIONS"));
 //BA.debugLineNum = 366;BA.debugLine="ChartTitle.TextSize = 16";
_charttitle.setTextSize((float) (16));
 //BA.debugLineNum = 367;BA.debugLine="ChartTitle.TextColor = Colors.RGB(30, 80, 130)";
_charttitle.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (30),(int) (80),(int) (130)));
 //BA.debugLineNum = 368;BA.debugLine="ChartTitle.Typeface = Typeface.DEFAULT_BOLD";
_charttitle.setTypeface(anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD);
 //BA.debugLineNum = 370;BA.debugLine="SV.Panel.AddView(ChartTitle, _         DipToCurre";
mostCurrent._sv.getPanel().AddView((android.view.View)(_charttitle.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (15)),_y,(int) (_w-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30)));
 //BA.debugLineNum = 374;BA.debugLine="Y = Y + DipToCurrent(35)";
_y = (int) (_y+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (35)));
 //BA.debugLineNum = 378;BA.debugLine="ChartPanel.Initialize(\"\")";
mostCurrent._chartpanel.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 379;BA.debugLine="ChartPanel.Color = Colors.RGB(248, 250, 253)";
mostCurrent._chartpanel.setColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (248),(int) (250),(int) (253)));
 //BA.debugLineNum = 381;BA.debugLine="SV.Panel.AddView(ChartPanel, _         DipToCurre";
mostCurrent._sv.getPanel().AddView((android.view.View)(mostCurrent._chartpanel.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_y,(int) (_w-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (390)));
 //BA.debugLineNum = 385;BA.debugLine="Y = Y + DipToCurrent(405)";
_y = (int) (_y+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (405)));
 //BA.debugLineNum = 389;BA.debugLine="Dim Legend As Label";
_legend = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 390;BA.debugLine="Legend.Initialize(\"\")";
_legend.Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 392;BA.debugLine="Legend.Text = \"GREEN: Positive     RED: Negative\"";
_legend.setText(BA.ObjectToCharSequence("GREEN: Positive     RED: Negative"));
 //BA.debugLineNum = 393;BA.debugLine="Legend.TextSize = 11";
_legend.setTextSize((float) (11));
 //BA.debugLineNum = 394;BA.debugLine="Legend.TextColor = Colors.Gray";
_legend.setTextColor(anywheresoftware.b4a.keywords.Common.Colors.Gray);
 //BA.debugLineNum = 395;BA.debugLine="Legend.Gravity = Gravity.CENTER";
_legend.setGravity(anywheresoftware.b4a.keywords.Common.Gravity.CENTER);
 //BA.debugLineNum = 397;BA.debugLine="SV.Panel.AddView(Legend, _         DipToCurrent(1";
mostCurrent._sv.getPanel().AddView((android.view.View)(_legend.getObject()),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10)),_y,(int) (_w-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20))),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (30)));
 //BA.debugLineNum = 401;BA.debugLine="Y = Y + DipToCurrent(40)";
_y = (int) (_y+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (40)));
 //BA.debugLineNum = 403;BA.debugLine="SV.Panel.Height = Y";
mostCurrent._sv.getPanel().setHeight(_y);
 //BA.debugLineNum = 405;BA.debugLine="End Sub";
return "";
}
public static String  _drawshapchart() throws Exception{
int _cw = 0;
double _maxabs = 0;
int _i = 0;
int _centerx = 0;
int _halfwidth = 0;
int _topy = 0;
int _rowheight = 0;
int _bary = 0;
double _v = 0;
String _valuetext = "";
int _barwidth = 0;
int _barleft = 0;
int _barright = 0;
int _barcolor = 0;
anywheresoftware.b4a.objects.drawable.CanvasWrapper.RectWrapper _r = null;
 //BA.debugLineNum = 555;BA.debugLine="Sub DrawSHAPChart";
 //BA.debugLineNum = 557;BA.debugLine="SHAPCanvas.Initialize(ChartPanel)";
mostCurrent._shapcanvas.Initialize((android.view.View)(mostCurrent._chartpanel.getObject()));
 //BA.debugLineNum = 559;BA.debugLine="Dim CW As Int = ChartPanel.Width";
_cw = mostCurrent._chartpanel.getWidth();
 //BA.debugLineNum = 561;BA.debugLine="SHAPCanvas.DrawColor(Colors.RGB(248, 250, 253))";
mostCurrent._shapcanvas.DrawColor(anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (248),(int) (250),(int) (253)));
 //BA.debugLineNum = 565;BA.debugLine="Dim MaxAbs As Double = 0";
_maxabs = 0;
 //BA.debugLineNum = 567;BA.debugLine="For i = 0 To NF - 1";
{
final int step5 = 1;
final int limit5 = (int) (_nf-1);
_i = (int) (0) ;
for (;_i <= limit5 ;_i = _i + step5 ) {
 //BA.debugLineNum = 569;BA.debugLine="If Abs(SHAPValues(i)) > MaxAbs Then";
if (anywheresoftware.b4a.keywords.Common.Abs(_shapvalues[_i])>_maxabs) { 
 //BA.debugLineNum = 570;BA.debugLine="MaxAbs = Abs(SHAPValues(i))";
_maxabs = anywheresoftware.b4a.keywords.Common.Abs(_shapvalues[_i]);
 };
 }
};
 //BA.debugLineNum = 575;BA.debugLine="If MaxAbs = 0 Then MaxAbs = 0.000001";
if (_maxabs==0) { 
_maxabs = 0.000001;};
 //BA.debugLineNum = 577;BA.debugLine="Dim CenterX As Int";
_centerx = 0;
 //BA.debugLineNum = 578;BA.debugLine="CenterX = CW / 2";
_centerx = (int) (_cw/(double)2);
 //BA.debugLineNum = 580;BA.debugLine="Dim HalfWidth As Int";
_halfwidth = 0;
 //BA.debugLineNum = 581;BA.debugLine="HalfWidth = CenterX - DipToCurrent(20)";
_halfwidth = (int) (_centerx-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (20)));
 //BA.debugLineNum = 583;BA.debugLine="Dim TopY As Int";
_topy = 0;
 //BA.debugLineNum = 584;BA.debugLine="TopY = DipToCurrent(45)";
_topy = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (45));
 //BA.debugLineNum = 586;BA.debugLine="Dim RowHeight As Int";
_rowheight = 0;
 //BA.debugLineNum = 587;BA.debugLine="RowHeight = DipToCurrent(46)";
_rowheight = anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (46));
 //BA.debugLineNum = 591;BA.debugLine="SHAPCanvas.DrawText( _         \"NEGATIVE\", _";
mostCurrent._shapcanvas.DrawText(mostCurrent.activityBA,"NEGATIVE",(float) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12))),(float) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25))),anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD,(float) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10))),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (210),(int) (70),(int) (70)),BA.getEnumFromString(android.graphics.Paint.Align.class,"LEFT"));
 //BA.debugLineNum = 600;BA.debugLine="SHAPCanvas.DrawText( _         \"POSITIVE\", _";
mostCurrent._shapcanvas.DrawText(mostCurrent.activityBA,"POSITIVE",(float) (_cw-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12))),(float) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (25))),anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD,(float) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10))),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (20),(int) (145),(int) (80)),BA.getEnumFromString(android.graphics.Paint.Align.class,"RIGHT"));
 //BA.debugLineNum = 611;BA.debugLine="SHAPCanvas.DrawLine( _         CenterX, _";
mostCurrent._shapcanvas.DrawLine((float) (_centerx),(float) (_topy),(float) (_centerx),(float) (_topy+_nf*_rowheight),anywheresoftware.b4a.keywords.Common.Colors.DarkGray,(float) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1))));
 //BA.debugLineNum = 621;BA.debugLine="For i = 0 To NF - 1";
{
final int step22 = 1;
final int limit22 = (int) (_nf-1);
_i = (int) (0) ;
for (;_i <= limit22 ;_i = _i + step22 ) {
 //BA.debugLineNum = 623;BA.debugLine="Dim BarY As Int";
_bary = 0;
 //BA.debugLineNum = 624;BA.debugLine="BarY = TopY + i * RowHeight";
_bary = (int) (_topy+_i*_rowheight);
 //BA.debugLineNum = 626;BA.debugLine="Dim V As Double";
_v = 0;
 //BA.debugLineNum = 627;BA.debugLine="V = SHAPValues(i)";
_v = _shapvalues[_i];
 //BA.debugLineNum = 631;BA.debugLine="SHAPCanvas.DrawText( _             FeatureLabels";
mostCurrent._shapcanvas.DrawText(mostCurrent.activityBA,mostCurrent._featurelabels[_i],(float) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12))),(float) (_bary+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (13))),anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD,(float) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10))),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (40),(int) (50),(int) (65)),BA.getEnumFromString(android.graphics.Paint.Align.class,"LEFT"));
 //BA.debugLineNum = 642;BA.debugLine="Dim ValueText As String";
_valuetext = "";
 //BA.debugLineNum = 644;BA.debugLine="If V >= 0 Then";
if (_v>=0) { 
 //BA.debugLineNum = 645;BA.debugLine="ValueText = \"+\" & NumberFormat2(V, 1, 4, 4, Fal";
_valuetext = "+"+anywheresoftware.b4a.keywords.Common.NumberFormat2(_v,(int) (1),(int) (4),(int) (4),anywheresoftware.b4a.keywords.Common.False);
 }else {
 //BA.debugLineNum = 647;BA.debugLine="ValueText = NumberFormat2(V, 1, 4, 4, False)";
_valuetext = anywheresoftware.b4a.keywords.Common.NumberFormat2(_v,(int) (1),(int) (4),(int) (4),anywheresoftware.b4a.keywords.Common.False);
 };
 //BA.debugLineNum = 650;BA.debugLine="SHAPCanvas.DrawText( _             ValueText, _";
mostCurrent._shapcanvas.DrawText(mostCurrent.activityBA,_valuetext,(float) (_cw-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (12))),(float) (_bary+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (13))),anywheresoftware.b4a.keywords.Common.Typeface.DEFAULT_BOLD,(float) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10))),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (50),(int) (60),(int) (75)),BA.getEnumFromString(android.graphics.Paint.Align.class,"RIGHT"));
 //BA.debugLineNum = 661;BA.debugLine="Dim BarWidth As Int";
_barwidth = 0;
 //BA.debugLineNum = 662;BA.debugLine="BarWidth = Abs(V) / MaxAbs * (HalfWidth - DipToC";
_barwidth = (int) (anywheresoftware.b4a.keywords.Common.Abs(_v)/(double)_maxabs*(_halfwidth-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5))));
 //BA.debugLineNum = 664;BA.debugLine="Dim BarLeft As Int";
_barleft = 0;
 //BA.debugLineNum = 665;BA.debugLine="Dim BarRight As Int";
_barright = 0;
 //BA.debugLineNum = 667;BA.debugLine="If V >= 0 Then";
if (_v>=0) { 
 //BA.debugLineNum = 669;BA.debugLine="BarLeft = CenterX";
_barleft = _centerx;
 //BA.debugLineNum = 670;BA.debugLine="BarRight = CenterX + BarWidth";
_barright = (int) (_centerx+_barwidth);
 }else {
 //BA.debugLineNum = 674;BA.debugLine="BarLeft = CenterX - BarWidth";
_barleft = (int) (_centerx-_barwidth);
 //BA.debugLineNum = 675;BA.debugLine="BarRight = CenterX";
_barright = _centerx;
 };
 //BA.debugLineNum = 681;BA.debugLine="Dim BarColor As Int";
_barcolor = 0;
 //BA.debugLineNum = 683;BA.debugLine="If V >= 0 Then";
if (_v>=0) { 
 //BA.debugLineNum = 684;BA.debugLine="BarColor = Colors.RGB(35, 160, 95)";
_barcolor = anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (35),(int) (160),(int) (95));
 }else {
 //BA.debugLineNum = 686;BA.debugLine="BarColor = Colors.RGB(220, 75, 75)";
_barcolor = anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (220),(int) (75),(int) (75));
 };
 //BA.debugLineNum = 691;BA.debugLine="Dim R As Rect";
_r = new anywheresoftware.b4a.objects.drawable.CanvasWrapper.RectWrapper();
 //BA.debugLineNum = 692;BA.debugLine="R.Initialize( _             BarLeft, _";
_r.Initialize(_barleft,(int) (_bary+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (19))),_barright,(int) (_bary+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (32))));
 //BA.debugLineNum = 698;BA.debugLine="SHAPCanvas.DrawRect(R, BarColor, True, 0)";
mostCurrent._shapcanvas.DrawRect((android.graphics.Rect)(_r.getObject()),_barcolor,anywheresoftware.b4a.keywords.Common.True,(float) (0));
 //BA.debugLineNum = 702;BA.debugLine="If i < NF - 1 Then";
if (_i<_nf-1) { 
 //BA.debugLineNum = 704;BA.debugLine="SHAPCanvas.DrawLine( _                 DipToCur";
mostCurrent._shapcanvas.DrawLine((float) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10))),(float) (_bary+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (40))),(float) (_cw-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (10))),(float) (_bary+anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (40))),anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (225),(int) (230),(int) (235)),(float) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (1))));
 };
 }
};
 //BA.debugLineNum = 716;BA.debugLine="End Sub";
return "";
}
public static String  _extractreportfield(String _report,String _fieldname) throws Exception{
String[] _lines = null;
int _i = 0;
String _linetext = "";
 //BA.debugLineNum = 450;BA.debugLine="Sub ExtractReportField(Report As String, FieldName";
 //BA.debugLineNum = 452;BA.debugLine="Dim Lines() As String";
_lines = new String[(int) (0)];
java.util.Arrays.fill(_lines,"");
 //BA.debugLineNum = 453;BA.debugLine="Lines = Regex.Split(CRLF, Report)";
_lines = anywheresoftware.b4a.keywords.Common.Regex.Split(anywheresoftware.b4a.keywords.Common.CRLF,_report);
 //BA.debugLineNum = 455;BA.debugLine="For i = 0 To Lines.Length - 1";
{
final int step3 = 1;
final int limit3 = (int) (_lines.length-1);
_i = (int) (0) ;
for (;_i <= limit3 ;_i = _i + step3 ) {
 //BA.debugLineNum = 457;BA.debugLine="Dim LineText As String";
_linetext = "";
 //BA.debugLineNum = 458;BA.debugLine="LineText = Lines(i).Trim";
_linetext = _lines[_i].trim();
 //BA.debugLineNum = 460;BA.debugLine="If LineText.StartsWith(FieldName) Then";
if (_linetext.startsWith(_fieldname)) { 
 //BA.debugLineNum = 462;BA.debugLine="Return LineText.SubString(FieldName.Length).Tri";
if (true) return _linetext.substring(_fieldname.length()).trim();
 };
 }
};
 //BA.debugLineNum = 468;BA.debugLine="Return \"\"";
if (true) return "";
 //BA.debugLineNum = 470;BA.debugLine="End Sub";
return "";
}
public static String  _globals() throws Exception{
 //BA.debugLineNum = 19;BA.debugLine="Sub Globals";
 //BA.debugLineNum = 21;BA.debugLine="Private Model As XGBoostSHAPModel";
mostCurrent._model = new b4a.example.xgboostshapmodel();
 //BA.debugLineNum = 22;BA.debugLine="Private ModelReady As Boolean = False";
_modelready = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 24;BA.debugLine="Private SV As ScrollView";
mostCurrent._sv = new anywheresoftware.b4a.objects.ScrollViewWrapper();
 //BA.debugLineNum = 26;BA.debugLine="Private LblTitle As Label";
mostCurrent._lbltitle = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 27;BA.debugLine="Private LblStatus As Label";
mostCurrent._lblstatus = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 28;BA.debugLine="Private LblResult As Label";
mostCurrent._lblresult = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 29;BA.debugLine="Private LblDetails As Label";
mostCurrent._lbldetails = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 31;BA.debugLine="Private BtnPredict As Button";
mostCurrent._btnpredict = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 33;BA.debugLine="Private Sliders(NF) As SeekBar";
mostCurrent._sliders = new anywheresoftware.b4a.objects.SeekBarWrapper[_nf];
{
int d0 = mostCurrent._sliders.length;
for (int i0 = 0;i0 < d0;i0++) {
mostCurrent._sliders[i0] = new anywheresoftware.b4a.objects.SeekBarWrapper();
}
}
;
 //BA.debugLineNum = 34;BA.debugLine="Private ValueLabels(NF) As Label";
mostCurrent._valuelabels = new anywheresoftware.b4a.objects.LabelWrapper[_nf];
{
int d0 = mostCurrent._valuelabels.length;
for (int i0 = 0;i0 < d0;i0++) {
mostCurrent._valuelabels[i0] = new anywheresoftware.b4a.objects.LabelWrapper();
}
}
;
 //BA.debugLineNum = 35;BA.debugLine="Private FeatureLabels(NF) As String";
mostCurrent._featurelabels = new String[_nf];
java.util.Arrays.fill(mostCurrent._featurelabels,"");
 //BA.debugLineNum = 37;BA.debugLine="Private MinValues(NF) As Double";
_minvalues = new double[_nf];
;
 //BA.debugLineNum = 38;BA.debugLine="Private MaxValues(NF) As Double";
_maxvalues = new double[_nf];
;
 //BA.debugLineNum = 39;BA.debugLine="Private Scales(NF) As Int";
_scales = new int[_nf];
;
 //BA.debugLineNum = 40;BA.debugLine="Private MinTicks(NF) As Int";
_minticks = new int[_nf];
;
 //BA.debugLineNum = 42;BA.debugLine="Private CurrentValues(NF) As Double";
_currentvalues = new double[_nf];
;
 //BA.debugLineNum = 44;BA.debugLine="Private ChartPanel As Panel";
mostCurrent._chartpanel = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 45;BA.debugLine="Private SHAPCanvas As Canvas";
mostCurrent._shapcanvas = new anywheresoftware.b4a.objects.drawable.CanvasWrapper();
 //BA.debugLineNum = 47;BA.debugLine="Private SHAPValues(NF) As Double";
_shapvalues = new double[_nf];
;
 //BA.debugLineNum = 49;BA.debugLine="Private SHAPModel As XGBoostSHAPModel";
mostCurrent._shapmodel = new b4a.example.xgboostshapmodel();
 //BA.debugLineNum = 51;BA.debugLine="End Sub";
return "";
}
public static String  _initializefeaturenames() throws Exception{
 //BA.debugLineNum = 110;BA.debugLine="Sub InitializeFeatureNames";
 //BA.debugLineNum = 112;BA.debugLine="FeatureLabels(0) = \"Nitrogen\"";
mostCurrent._featurelabels[(int) (0)] = "Nitrogen";
 //BA.debugLineNum = 113;BA.debugLine="FeatureLabels(1) = \"Phosphorus\"";
mostCurrent._featurelabels[(int) (1)] = "Phosphorus";
 //BA.debugLineNum = 114;BA.debugLine="FeatureLabels(2) = \"Potassium\"";
mostCurrent._featurelabels[(int) (2)] = "Potassium";
 //BA.debugLineNum = 115;BA.debugLine="FeatureLabels(3) = \"Temperature\"";
mostCurrent._featurelabels[(int) (3)] = "Temperature";
 //BA.debugLineNum = 116;BA.debugLine="FeatureLabels(4) = \"Humidity\"";
mostCurrent._featurelabels[(int) (4)] = "Humidity";
 //BA.debugLineNum = 117;BA.debugLine="FeatureLabels(5) = \"Soil pH\"";
mostCurrent._featurelabels[(int) (5)] = "Soil pH";
 //BA.debugLineNum = 118;BA.debugLine="FeatureLabels(6) = \"Rainfall\"";
mostCurrent._featurelabels[(int) (6)] = "Rainfall";
 //BA.debugLineNum = 120;BA.debugLine="End Sub";
return "";
}
public static String  _initializefeatureranges() throws Exception{
int _i = 0;
 //BA.debugLineNum = 127;BA.debugLine="Sub InitializeFeatureRanges";
 //BA.debugLineNum = 129;BA.debugLine="MinValues(0) = 0";
_minvalues[(int) (0)] = 0;
 //BA.debugLineNum = 130;BA.debugLine="MinValues(1) = 5";
_minvalues[(int) (1)] = 5;
 //BA.debugLineNum = 131;BA.debugLine="MinValues(2) = 5";
_minvalues[(int) (2)] = 5;
 //BA.debugLineNum = 132;BA.debugLine="MinValues(3) = 8.825675";
_minvalues[(int) (3)] = 8.825675;
 //BA.debugLineNum = 133;BA.debugLine="MinValues(4) = 14.258040";
_minvalues[(int) (4)] = 14.258040;
 //BA.debugLineNum = 134;BA.debugLine="MinValues(5) = 3.504752";
_minvalues[(int) (5)] = 3.504752;
 //BA.debugLineNum = 135;BA.debugLine="MinValues(6) = 20.211267";
_minvalues[(int) (6)] = 20.211267;
 //BA.debugLineNum = 137;BA.debugLine="MaxValues(0) = 140";
_maxvalues[(int) (0)] = 140;
 //BA.debugLineNum = 138;BA.debugLine="MaxValues(1) = 145";
_maxvalues[(int) (1)] = 145;
 //BA.debugLineNum = 139;BA.debugLine="MaxValues(2) = 205";
_maxvalues[(int) (2)] = 205;
 //BA.debugLineNum = 140;BA.debugLine="MaxValues(3) = 43.675493";
_maxvalues[(int) (3)] = 43.675493;
 //BA.debugLineNum = 141;BA.debugLine="MaxValues(4) = 99.981876";
_maxvalues[(int) (4)] = 99.981876;
 //BA.debugLineNum = 142;BA.debugLine="MaxValues(5) = 9.935091";
_maxvalues[(int) (5)] = 9.935091;
 //BA.debugLineNum = 143;BA.debugLine="MaxValues(6) = 298.560117";
_maxvalues[(int) (6)] = 298.560117;
 //BA.debugLineNum = 145;BA.debugLine="Scales(0) = 1";
_scales[(int) (0)] = (int) (1);
 //BA.debugLineNum = 146;BA.debugLine="Scales(1) = 1";
_scales[(int) (1)] = (int) (1);
 //BA.debugLineNum = 147;BA.debugLine="Scales(2) = 1";
_scales[(int) (2)] = (int) (1);
 //BA.debugLineNum = 149;BA.debugLine="Scales(3) = 100";
_scales[(int) (3)] = (int) (100);
 //BA.debugLineNum = 150;BA.debugLine="Scales(4) = 100";
_scales[(int) (4)] = (int) (100);
 //BA.debugLineNum = 151;BA.debugLine="Scales(5) = 100";
_scales[(int) (5)] = (int) (100);
 //BA.debugLineNum = 152;BA.debugLine="Scales(6) = 100";
_scales[(int) (6)] = (int) (100);
 //BA.debugLineNum = 154;BA.debugLine="For i = 0 To NF - 1";
{
final int step22 = 1;
final int limit22 = (int) (_nf-1);
_i = (int) (0) ;
for (;_i <= limit22 ;_i = _i + step22 ) {
 //BA.debugLineNum = 155;BA.debugLine="MinTicks(i) = Round(MinValues(i) * Scales(i))";
_minticks[_i] = (int) (anywheresoftware.b4a.keywords.Common.Round(_minvalues[_i]*_scales[_i]));
 }
};
 //BA.debugLineNum = 158;BA.debugLine="End Sub";
return "";
}
public static String  _inputslider_valuechanged(int _value,boolean _userchanged) throws Exception{
anywheresoftware.b4a.objects.SeekBarWrapper _sb = null;
int _index = 0;
 //BA.debugLineNum = 412;BA.debugLine="Sub InputSlider_ValueChanged (Value As Int, UserCh";
 //BA.debugLineNum = 414;BA.debugLine="Dim SB As SeekBar = Sender";
_sb = new anywheresoftware.b4a.objects.SeekBarWrapper();
_sb = (anywheresoftware.b4a.objects.SeekBarWrapper) anywheresoftware.b4a.AbsObjectWrapper.ConvertToWrapper(new anywheresoftware.b4a.objects.SeekBarWrapper(), (android.widget.SeekBar)(anywheresoftware.b4a.keywords.Common.Sender(mostCurrent.activityBA)));
 //BA.debugLineNum = 415;BA.debugLine="Dim Index As Int = SB.Tag";
_index = (int)(BA.ObjectToNumber(_sb.getTag()));
 //BA.debugLineNum = 417;BA.debugLine="CurrentValues(Index) = _         (MinTicks(Index)";
_currentvalues[_index] = (_minticks[_index]+_value)/(double)_scales[_index];
 //BA.debugLineNum = 420;BA.debugLine="UpdateValueLabel(Index)";
_updatevaluelabel(_index);
 //BA.debugLineNum = 422;BA.debugLine="End Sub";
return "";
}
public static boolean  _parseshapvalues(String _report) throws Exception{
String[] _lines = null;
int _count = 0;
int _i = 0;
String _linetext = "";
int _shapposition = 0;
int _equalposition = 0;
String _valuetext = "";
int _spaceposition = 0;
 //BA.debugLineNum = 483;BA.debugLine="Sub ParseSHAPValues(Report As String) As Boolean";
 //BA.debugLineNum = 485;BA.debugLine="Dim Lines() As String";
_lines = new String[(int) (0)];
java.util.Arrays.fill(_lines,"");
 //BA.debugLineNum = 486;BA.debugLine="Lines = Regex.Split(CRLF, Report)";
_lines = anywheresoftware.b4a.keywords.Common.Regex.Split(anywheresoftware.b4a.keywords.Common.CRLF,_report);
 //BA.debugLineNum = 488;BA.debugLine="Dim Count As Int = 0";
_count = (int) (0);
 //BA.debugLineNum = 490;BA.debugLine="For i = 0 To Lines.Length - 1";
{
final int step4 = 1;
final int limit4 = (int) (_lines.length-1);
_i = (int) (0) ;
for (;_i <= limit4 ;_i = _i + step4 ) {
 //BA.debugLineNum = 492;BA.debugLine="Dim LineText As String";
_linetext = "";
 //BA.debugLineNum = 493;BA.debugLine="LineText = Lines(i).Trim";
_linetext = _lines[_i].trim();
 //BA.debugLineNum = 497;BA.debugLine="If LineText.Contains(\"SHAP\") Then";
if (_linetext.contains("SHAP")) { 
 //BA.debugLineNum = 501;BA.debugLine="Dim SHAPPosition As Int";
_shapposition = 0;
 //BA.debugLineNum = 502;BA.debugLine="SHAPPosition = LineText.IndexOf(\"SHAP\")";
_shapposition = _linetext.indexOf("SHAP");
 //BA.debugLineNum = 506;BA.debugLine="Dim EqualPosition As Int";
_equalposition = 0;
 //BA.debugLineNum = 507;BA.debugLine="EqualPosition = LineText.IndexOf2(\"=\", SHAPPosi";
_equalposition = _linetext.indexOf("=",_shapposition);
 //BA.debugLineNum = 509;BA.debugLine="If EqualPosition >= 0 Then";
if (_equalposition>=0) { 
 //BA.debugLineNum = 511;BA.debugLine="Dim ValueText As String";
_valuetext = "";
 //BA.debugLineNum = 512;BA.debugLine="ValueText = LineText.SubString(EqualPosition +";
_valuetext = _linetext.substring((int) (_equalposition+1)).trim();
 //BA.debugLineNum = 516;BA.debugLine="Dim SpacePosition As Int";
_spaceposition = 0;
 //BA.debugLineNum = 517;BA.debugLine="SpacePosition = ValueText.IndexOf(\" \")";
_spaceposition = _valuetext.indexOf(" ");
 //BA.debugLineNum = 519;BA.debugLine="If SpacePosition >= 0 Then";
if (_spaceposition>=0) { 
 //BA.debugLineNum = 520;BA.debugLine="ValueText = ValueText.SubString2(0, SpacePosi";
_valuetext = _valuetext.substring((int) (0),_spaceposition).trim();
 };
 //BA.debugLineNum = 523;BA.debugLine="If IsNumber(ValueText) Then";
if (anywheresoftware.b4a.keywords.Common.IsNumber(_valuetext)) { 
 //BA.debugLineNum = 525;BA.debugLine="If Count < NF Then";
if (_count<_nf) { 
 //BA.debugLineNum = 527;BA.debugLine="SHAPValues(Count) = ValueText";
_shapvalues[_count] = (double)(Double.parseDouble(_valuetext));
 //BA.debugLineNum = 529;BA.debugLine="Log(FeatureLabels(Count) & _";
anywheresoftware.b4a.keywords.Common.LogImpl("4589870",mostCurrent._featurelabels[_count]+" SHAP = "+BA.NumberToString(_shapvalues[_count]),0);
 //BA.debugLineNum = 532;BA.debugLine="Count = Count + 1";
_count = (int) (_count+1);
 };
 };
 };
 };
 }
};
 //BA.debugLineNum = 544;BA.debugLine="Log(\"Total SHAP values extracted: \" & Count)";
anywheresoftware.b4a.keywords.Common.LogImpl("4589885","Total SHAP values extracted: "+BA.NumberToString(_count),0);
 //BA.debugLineNum = 546;BA.debugLine="Return Count = NF";
if (true) return _count==_nf;
 //BA.debugLineNum = 548;BA.debugLine="End Sub";
return false;
}

public static void initializeProcessGlobals() {
    
    if (main.processGlobalsRun == false) {
	    main.processGlobalsRun = true;
		try {
		        main._process_globals();
		
        } catch (Exception e) {
			throw new RuntimeException(e);
		}
    }
}public static String  _process_globals() throws Exception{
 //BA.debugLineNum = 15;BA.debugLine="Sub Process_Globals";
 //BA.debugLineNum = 16;BA.debugLine="Private Const NF As Int = 7";
_nf = (int) (7);
 //BA.debugLineNum = 17;BA.debugLine="End Sub";
return "";
}
public static String  _runshapvalidation20() throws Exception{
 //BA.debugLineNum = 861;BA.debugLine="Sub RunSHAPValidation20";
 //BA.debugLineNum = 863;BA.debugLine="Log(\"========================================\")";
anywheresoftware.b4a.keywords.Common.LogImpl("4917506","========================================",0);
 //BA.debugLineNum = 864;BA.debugLine="Log(\"B4A SHAP VALIDATION - 20 SAMPLES\")";
anywheresoftware.b4a.keywords.Common.LogImpl("4917507","B4A SHAP VALIDATION - 20 SAMPLES",0);
 //BA.debugLineNum = 865;BA.debugLine="Log(\"========================================\")";
anywheresoftware.b4a.keywords.Common.LogImpl("4917508","========================================",0);
 //BA.debugLineNum = 869;BA.debugLine="Log(\"SAMPLE 1\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917512","SAMPLE 1",0);
 //BA.debugLineNum = 870;BA.debugLine="Log(SHAPModel.PredictAndExplain(8, 26, 36, 18.783";
anywheresoftware.b4a.keywords.Common.LogImpl("4917513",mostCurrent._shapmodel._predictandexplain /*String*/ (8,26,36,18.78359608,87.4024767,6.804781106,102.5184759),0);
 //BA.debugLineNum = 872;BA.debugLine="Log(\"SAMPLE 2\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917515","SAMPLE 2",0);
 //BA.debugLineNum = 873;BA.debugLine="Log(SHAPModel.PredictAndExplain(84, 27, 29, 23.32";
anywheresoftware.b4a.keywords.Common.LogImpl("4917516",mostCurrent._shapmodel._predictandexplain /*String*/ (84,27,29,23.32293161,53.00366334,7.167092586,168.2644287),0);
 //BA.debugLineNum = 875;BA.debugLine="Log(\"SAMPLE 3\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917518","SAMPLE 3",0);
 //BA.debugLineNum = 876;BA.debugLine="Log(SHAPModel.PredictAndExplain(99, 70, 46, 26.59";
anywheresoftware.b4a.keywords.Common.LogImpl("4917519",mostCurrent._shapmodel._predictandexplain /*String*/ (99,70,46,26.59580783,82.99556744,5.727469947,100.5123341),0);
 //BA.debugLineNum = 878;BA.debugLine="Log(\"SAMPLE 4\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917521","SAMPLE 4",0);
 //BA.debugLineNum = 879;BA.debugLine="Log(SHAPModel.PredictAndExplain(90, 14, 52, 24.84";
anywheresoftware.b4a.keywords.Common.LogImpl("4917522",mostCurrent._shapmodel._predictandexplain /*String*/ (90,14,52,24.84740848,89.20454622,6.391858432,59.67927244),0);
 //BA.debugLineNum = 881;BA.debugLine="Log(\"SAMPLE 5\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917524","SAMPLE 5",0);
 //BA.debugLineNum = 882;BA.debugLine="Log(SHAPModel.PredictAndExplain(36, 29, 13, 20.68";
anywheresoftware.b4a.keywords.Common.LogImpl("4917525",mostCurrent._shapmodel._predictandexplain /*String*/ (36,29,13,20.68185224,90.91510525,7.829507245,109.7513927),0);
 //BA.debugLineNum = 884;BA.debugLine="Log(\"SAMPLE 6\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917527","SAMPLE 6",0);
 //BA.debugLineNum = 885;BA.debugLine="Log(SHAPModel.PredictAndExplain(69, 60, 54, 36.32";
anywheresoftware.b4a.keywords.Common.LogImpl("4917528",mostCurrent._shapmodel._predictandexplain /*String*/ (69,60,54,36.32268069,93.06134398,6.98992719,141.1736926),0);
 //BA.debugLineNum = 887;BA.debugLine="Log(\"SAMPLE 7\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917530","SAMPLE 7",0);
 //BA.debugLineNum = 888;BA.debugLine="Log(SHAPModel.PredictAndExplain(35, 131, 203, 22.";
anywheresoftware.b4a.keywords.Common.LogImpl("4917531",mostCurrent._shapmodel._predictandexplain /*String*/ (35,131,203,22.42776057,93.91722423,5.893490899,102.7230739),0);
 //BA.debugLineNum = 890;BA.debugLine="Log(\"SAMPLE 8\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917533","SAMPLE 8",0);
 //BA.debugLineNum = 891;BA.debugLine="Log(SHAPModel.PredictAndExplain(13, 61, 24, 18.29";
anywheresoftware.b4a.keywords.Common.LogImpl("4917534",mostCurrent._shapmodel._predictandexplain /*String*/ (13,61,24,18.29783597,69.6897615,7.629910253,49.39111479),0);
 //BA.debugLineNum = 893;BA.debugLine="Log(\"SAMPLE 9\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917536","SAMPLE 9",0);
 //BA.debugLineNum = 894;BA.debugLine="Log(SHAPModel.PredictAndExplain(110, 25, 54, 28.9";
anywheresoftware.b4a.keywords.Common.LogImpl("4917537",mostCurrent._shapmodel._predictandexplain /*String*/ (110,25,54,28.91105641,90.78413842,6.425930938,23.44398467),0);
 //BA.debugLineNum = 896;BA.debugLine="Log(\"SAMPLE 10\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917539","SAMPLE 10",0);
 //BA.debugLineNum = 897;BA.debugLine="Log(SHAPModel.PredictAndExplain(140, 45, 15, 25.5";
anywheresoftware.b4a.keywords.Common.LogImpl("4917540",mostCurrent._shapmodel._predictandexplain /*String*/ (140,45,15,25.5308271,80.04662756,5.801047545,99.39557151),0);
 //BA.debugLineNum = 899;BA.debugLine="Log(\"SAMPLE 11\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917542","SAMPLE 11",0);
 //BA.debugLineNum = 900;BA.debugLine="Log(SHAPModel.PredictAndExplain(62, 52, 16, 22.27";
anywheresoftware.b4a.keywords.Common.LogImpl("4917543",mostCurrent._shapmodel._predictandexplain /*String*/ (62,52,16,22.27526694,58.84015925,6.967057762,63.87020584),0);
 //BA.debugLineNum = 902;BA.debugLine="Log(\"SAMPLE 12\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917545","SAMPLE 12",0);
 //BA.debugLineNum = 903;BA.debugLine="Log(SHAPModel.PredictAndExplain(87, 28, 35, 26.56";
anywheresoftware.b4a.keywords.Common.LogImpl("4917546",mostCurrent._shapmodel._predictandexplain /*String*/ (87,28,35,26.5602777,57.1621814,6.759211911,152.0616227),0);
 //BA.debugLineNum = 905;BA.debugLine="Log(\"SAMPLE 13\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917548","SAMPLE 13",0);
 //BA.debugLineNum = 906;BA.debugLine="Log(SHAPModel.PredictAndExplain(20, 29, 10, 29.07";
anywheresoftware.b4a.keywords.Common.LogImpl("4917549",mostCurrent._shapmodel._predictandexplain /*String*/ (20,29,10,29.07412717,93.27189064,7.36549204,100.7896871),0);
 //BA.debugLineNum = 908;BA.debugLine="Log(\"SAMPLE 14\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917551","SAMPLE 14",0);
 //BA.debugLineNum = 909;BA.debugLine="Log(SHAPModel.PredictAndExplain(27, 139, 205, 22.";
anywheresoftware.b4a.keywords.Common.LogImpl("4917552",mostCurrent._shapmodel._predictandexplain /*String*/ (27,139,205,22.48403042,93.40819246,5.772179946,105.5473627),0);
 //BA.debugLineNum = 911;BA.debugLine="Log(\"SAMPLE 15\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917554","SAMPLE 15",0);
 //BA.debugLineNum = 912;BA.debugLine="Log(SHAPModel.PredictAndExplain(101, 31, 26, 26.7";
anywheresoftware.b4a.keywords.Common.LogImpl("4917555",mostCurrent._shapmodel._predictandexplain /*String*/ (101,31,26,26.70897548,69.71184111,6.861235184,158.8608887),0);
 //BA.debugLineNum = 914;BA.debugLine="Log(\"SAMPLE 16\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917557","SAMPLE 16",0);
 //BA.debugLineNum = 915;BA.debugLine="Log(SHAPModel.PredictAndExplain(60, 51, 36, 22.69";
anywheresoftware.b4a.keywords.Common.LogImpl("4917558",mostCurrent._shapmodel._predictandexplain /*String*/ (60,51,36,22.69657794,82.81088865,6.028321558,256.9964761),0);
 //BA.debugLineNum = 917;BA.debugLine="Log(\"SAMPLE 17\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917560","SAMPLE 17",0);
 //BA.debugLineNum = 918;BA.debugLine="Log(SHAPModel.PredictAndExplain(120, 7, 47, 24.24";
anywheresoftware.b4a.keywords.Common.LogImpl("4917561",mostCurrent._shapmodel._predictandexplain /*String*/ (120,7,47,24.24782473,83.03687902,6.653867608,54.7657624),0);
 //BA.debugLineNum = 920;BA.debugLine="Log(\"SAMPLE 18\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917563","SAMPLE 18",0);
 //BA.debugLineNum = 921;BA.debugLine="Log(SHAPModel.PredictAndExplain(18, 19, 27, 27.75";
anywheresoftware.b4a.keywords.Common.LogImpl("4917564",mostCurrent._shapmodel._predictandexplain /*String*/ (18,19,27,27.75518664,52.34605806,4.772385986,94.11213345),0);
 //BA.debugLineNum = 923;BA.debugLine="Log(\"SAMPLE 19\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917566","SAMPLE 19",0);
 //BA.debugLineNum = 924;BA.debugLine="Log(SHAPModel.PredictAndExplain(26, 63, 17, 29.87";
anywheresoftware.b4a.keywords.Common.LogImpl("4917567",mostCurrent._shapmodel._predictandexplain /*String*/ (26,63,17,29.87854588,65.73085206,6.950300686,44.95654782),0);
 //BA.debugLineNum = 926;BA.debugLine="Log(\"SAMPLE 20\" )";
anywheresoftware.b4a.keywords.Common.LogImpl("4917569","SAMPLE 20",0);
 //BA.debugLineNum = 927;BA.debugLine="Log(SHAPModel.PredictAndExplain(117, 26, 30, 27.9";
anywheresoftware.b4a.keywords.Common.LogImpl("4917570",mostCurrent._shapmodel._predictandexplain /*String*/ (117,26,30,27.92374437,67.96910852,7.079850922,115.2325531),0);
 //BA.debugLineNum = 931;BA.debugLine="End Sub";
return "";
}
public static String  _updatevaluelabel(int _index) throws Exception{
 //BA.debugLineNum = 429;BA.debugLine="Sub UpdateValueLabel(Index As Int)";
 //BA.debugLineNum = 431;BA.debugLine="If Scales(Index) = 1 Then";
if (_scales[_index]==1) { 
 //BA.debugLineNum = 433;BA.debugLine="ValueLabels(Index).Text = _             NumberFo";
mostCurrent._valuelabels[_index].setText(BA.ObjectToCharSequence(anywheresoftware.b4a.keywords.Common.NumberFormat2(_currentvalues[_index],(int) (1),(int) (0),(int) (0),anywheresoftware.b4a.keywords.Common.False)));
 }else {
 //BA.debugLineNum = 438;BA.debugLine="ValueLabels(Index).Text = _             NumberFo";
mostCurrent._valuelabels[_index].setText(BA.ObjectToCharSequence(anywheresoftware.b4a.keywords.Common.NumberFormat2(_currentvalues[_index],(int) (1),(int) (2),(int) (2),anywheresoftware.b4a.keywords.Common.False)));
 };
 //BA.debugLineNum = 443;BA.debugLine="End Sub";
return "";
}
}
