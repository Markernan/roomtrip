package com.example.roomtrip.login;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spannable;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.text.style.UnderlineSpan;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;

import com.example.roomtrip.MainActivity;
import com.example.roomtrip.R;
import com.example.roomtrip.adminhotel.AdminSession;
import com.example.roomtrip.cliente.HomeActivity;
import com.example.roomtrip.cliente.RegistroActivity;
import com.example.roomtrip.cliente.data.SesionClienteManager;
import com.example.roomtrip.data.api.AccesoTaxista;
import com.example.roomtrip.data.api.ApiException;
import com.example.roomtrip.data.api.TaxiServicios;
import com.example.roomtrip.data.firebase.UsuarioRepository;
import com.example.roomtrip.data.model.EstadoAprobacion;
import com.example.roomtrip.data.model.EstadoCuenta;
import com.example.roomtrip.data.model.PerfilUsuario;
import com.example.roomtrip.data.model.RolUsuario;
import com.example.roomtrip.databinding.ActivityLoginBinding;
import com.example.roomtrip.superadmin.DashboardActivity;
import com.example.roomtrip.taxista.SolicitadoActivity;
import com.example.roomtrip.taxista.data.SesionTaxistaManager;
import com.example.roomtrip.utils.ErroresFirebase;
import com.example.roomtrip.utils.RegistroEventos;
import com.example.roomtrip.utils.SesionFirebase;
import com.firebase.ui.auth.AuthUI;
import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract;
import com.firebase.ui.auth.IdpResponse;
import com.firebase.ui.auth.data.model.FirebaseAuthUIAuthenticationResult;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;

import java.util.Collections;
import java.util.List;

/**
 * Login único de la app (Lab 6).
 *
 * <ol>
 *   <li>Firebase Authentication con FirebaseUI: correo y contraseña o Google (Clase 10).</li>
 *   <li>Si se registró con correo, debe verificarlo (sendEmailVerification / reload).</li>
 *   <li>Se lee {@code usuarios/{uid}} en Firestore y se navega a la pantalla de su {@code rol}.</li>
 *   <li>Si no tiene documento: si el Superadmin lo invitó como administrador de un hotel se crea su
 *       perfil; si no, elige registrarse como cliente o pedir acceso como taxista.</li>
 * </ol>
 * La sesión queda abierta (Firebase la recuerda) y se vuelve a validar cada vez que se abre la app,
 * por si el Superadmin desactivó la cuenta.
 */
public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    // Clase 10: idioma de los correos de Firebase (español de América Latina)
    private static final String IDIOMA_CORREOS = "es-419";

    private ActivityLoginBinding binding;
    private UsuarioRepository usuarios;
    private boolean correoVerificacionEnviado;
    private OnBackPressedCallback volverDeCorreoCallback;

    // Resultado de las pantallas de FirebaseUI. Es un campo: debe registrarse antes de onStart
    private final ActivityResultLauncher<Intent> signInLauncher =
            registerForActivityResult(new FirebaseAuthUIActivityResultContract(), this::alVolverDeFirebaseUi);

    // "Completar registro" de un usuario autenticado sin perfil (por ejemplo, entró con Google)
    private final ActivityResultLauncher<Intent> completarRegistroLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), resultado -> {
                if (resultado.getResultCode() == RESULT_OK) {
                    validarUsuario(true);
                } else {
                    cerrarSesionFirebase();
                    mostrarCargando(false);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        usuarios = new UsuarioRepository();

        // Splash Screen animation
        binding.layoutSplash.postDelayed(() ->
            binding.layoutSplash.animate()
                    .alpha(0f)
                    .setDuration(400)
                    .withEndAction(() -> binding.layoutSplash.setVisibility(View.GONE))
                    .start(),
                1500
        );

        binding.btnContinuarEmail.setOnClickListener(v -> mostrarFormularioCorreo(true));
        binding.btnContinuarGoogle.setOnClickListener(v -> abrirFirebaseUiGoogle());
        binding.btnIniciarSesionEmail.setOnClickListener(v -> iniciarSesionConCorreo());
        binding.btnVolverOpciones.setOnClickListener(v -> mostrarFormularioCorreo(false));
        binding.tvOlvideContrasena.setOnClickListener(v -> enviarRecuperacionContrasena());
        binding.tvRegistrarse.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegistroActivity.class)));

        configurarFormularioCorreo();
        configurarTextoLegal();

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            // Firebase recuerda la sesión aunque se cierre la app (Clase 10, "Usuario logueado")
            validarUsuario(false);
        } else {
            // Las sesiones simuladas de los labs anteriores (sin cuenta de Firebase) ya no valen
            SesionFirebase.limpiarSesionesLocales(this);
        }
    }

    private void configurarTextoLegal() {
        TextView tvLegal = findViewById(R.id.tvLegal);
        if (tvLegal == null) return;
        String texto = "Al iniciar sesión o al crear una cuenta, aceptas nuestros términos y condiciones y la política de privacidad";
        SpannableString ss = new SpannableString(texto);

        int startTerminos = texto.indexOf("términos y condiciones");
        int endTerminos = startTerminos + "términos y condiciones".length();
        if (startTerminos >= 0) {
            ss.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.turquesa)), startTerminos, endTerminos, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            ss.setSpan(new UnderlineSpan(), startTerminos, endTerminos, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        int startPolitica = texto.indexOf("política de privacidad");
        int endPolitica = startPolitica + "política de privacidad".length();
        if (startPolitica >= 0) {
            ss.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.turquesa)), startPolitica, endPolitica, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            ss.setSpan(new UnderlineSpan(), startPolitica, endPolitica, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        tvLegal.setText(ss);
    }

    // ---------- Acceso con correo (estilo unificado) y Google (FirebaseUI) ----------

    private void configurarFormularioCorreo() {
        limpiarErrorAlEscribir(binding.tilCorreo, binding.etCorreoLogin);
        limpiarErrorAlEscribir(binding.tilContrasena, binding.etContrasenaLogin);

        binding.etContrasenaLogin.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                iniciarSesionConCorreo();
                return true;
            }
            return false;
        });

        volverDeCorreoCallback = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                mostrarFormularioCorreo(false);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, volverDeCorreoCallback);
    }

    private void limpiarErrorAlEscribir(TextInputLayout layout, TextInputEditText input) {
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                limpiarError(layout);
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
    }

    private void mostrarFormularioCorreo(boolean mostrar) {
        binding.layoutButtons.setVisibility(mostrar ? View.GONE : View.VISIBLE);
        binding.layoutEmailForm.setVisibility(mostrar ? View.VISIBLE : View.GONE);
        binding.tvAyudaLogin.setText(mostrar
                ? R.string.login_ayuda_correo
                : R.string.login_ayuda_inicial);

        if (volverDeCorreoCallback != null) {
            volverDeCorreoCallback.setEnabled(mostrar);
        }

        limpiarError(binding.tilCorreo);
        limpiarError(binding.tilContrasena);

        ViewGroup.LayoutParams lp = binding.ivIlustracionLogin.getLayoutParams();
        lp.width = dp(mostrar ? 116 : 180);
        lp.height = dp(mostrar ? 100 : 155);
        binding.ivIlustracionLogin.setLayoutParams(lp);

        if (mostrar) {
            binding.etCorreoLogin.requestFocus();
        } else {
            binding.etContrasenaLogin.setText("");
            ocultarTeclado();
        }
    }

    private int dp(int valor) {
        return Math.round(valor * getResources().getDisplayMetrics().density);
    }

    private void iniciarSesionConCorreo() {
        limpiarError(binding.tilCorreo);
        limpiarError(binding.tilContrasena);

        String correo = textoDe(binding.etCorreoLogin).trim();
        String contrasena = textoDe(binding.etContrasenaLogin);

        boolean valido = true;
        if (correo.isEmpty()) {
            binding.tilCorreo.setError(getString(R.string.cliente_campo_obligatorio));
            valido = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            binding.tilCorreo.setError(getString(R.string.cliente_correo_invalido));
            valido = false;
        }

        if (contrasena.isEmpty()) {
            binding.tilContrasena.setError(getString(R.string.cliente_campo_obligatorio));
            valido = false;
        }

        if (!valido) {
            if (binding.tilCorreo.getError() != null) {
                binding.etCorreoLogin.requestFocus();
            } else {
                binding.etContrasenaLogin.requestFocus();
            }
            return;
        }

        ocultarTeclado();
        mostrarCargando(true);
        FirebaseAuth.getInstance().signInWithEmailAndPassword(correo, contrasena)
                .addOnSuccessListener(resultado -> {
                    FirebaseUser usuario = resultado.getUser();
                    if (usuario != null) {
                        Log.d(TAG, "Firebase uid: " + usuario.getUid());
                    }
                    correoVerificacionEnviado = false;
                    validarUsuario(true);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "No se pudo iniciar sesión con correo", e);
                    if (e instanceof FirebaseAuthInvalidUserException
                            || e instanceof FirebaseAuthInvalidCredentialsException) {
                        intentarSincronizarTaxistaDesdeApi(correo, contrasena, e);
                    } else {
                        mostrarCargando(false);
                        manejarErrorLoginCorreo(e);
                    }
                });
    }

    private void intentarSincronizarTaxistaDesdeApi(String correo, String contrasena, Exception errorOriginal) {
        TaxiServicios.repositorio().buscarPorCorreo(correo,
                taxista -> {
                    AccesoTaxista.Resultado resultado = AccesoTaxista.desdeTaxista(taxista);
                    if (resultado != AccesoTaxista.Resultado.PERMITIDO) {
                        mostrarCargando(false);
                        if (resultado == AccesoTaxista.Resultado.PENDIENTE) {
                            rechazar(R.string.login_solicitud_pendiente);
                        } else if (resultado == AccesoTaxista.Resultado.RECHAZADO) {
                            rechazar(R.string.login_solicitud_rechazada);
                        } else {
                            manejarErrorLoginCorreo(errorOriginal);
                        }
                        return;
                    }

                    final String taxistaApiId = taxista.getId();
                    final String nombreTaxista = taxista.nombreCompleto();
                    final String placaTaxista = taxista.getPlaca();

                    FirebaseAuth.getInstance().createUserWithEmailAndPassword(correo, contrasena)
                            .addOnSuccessListener(resultadoAuth -> {
                                FirebaseUser nuevoUser = resultadoAuth.getUser();
                                if (nuevoUser == null) {
                                    mostrarCargando(false);
                                    manejarErrorLoginCorreo(errorOriginal);
                                    return;
                                }

                                PerfilUsuario perfilTaxista = PerfilUsuario.nuevaSolicitudTaxista(nombreTaxista, correo);
                                perfilTaxista.setRol(RolUsuario.TAXISTA);
                                perfilTaxista.setEstado(EstadoCuenta.ACTIVO);
                                perfilTaxista.setEstadoAprobacion(EstadoAprobacion.APROBADO);
                                if (placaTaxista != null) {
                                    perfilTaxista.setPlaca(placaTaxista);
                                }

                                usuarios.crear(nuevoUser.getUid(), perfilTaxista, ignorado -> {
                                    RegistroEventos.registrar(RegistroEventos.INICIO_SESION, RolUsuario.TAXISTA, "Sincronización automática de taxista desde API web");
                                    new SesionTaxistaManager(this).setIdTaxistaApi(taxistaApiId);
                                    correoVerificacionEnviado = false;
                                    validarPerfil(nuevoUser, true);
                                }, eCrear -> {
                                    Log.w(TAG, "No se pudo crear el perfil de Firestore para el taxista sincronizado", eCrear);
                                    mostrarCargando(false);
                                    manejarErrorLoginCorreo(errorOriginal);
                                });
                            })
                            .addOnFailureListener(eAuth -> {
                                Log.w(TAG, "No se pudo crear la cuenta de Firebase Auth para el taxista sincronizado", eAuth);
                                if (eAuth instanceof com.google.firebase.auth.FirebaseAuthUserCollisionException) {
                                    FirebaseAuth.getInstance().signInWithEmailAndPassword(correo, contrasena)
                                            .addOnSuccessListener(resLogin -> {
                                                FirebaseUser uExistente = resLogin.getUser();
                                                if (uExistente != null) {
                                                    usuarios.obtener(uExistente.getUid(), perfilExistente -> {
                                                        if (perfilExistente == null) {
                                                            PerfilUsuario perfilTaxista = PerfilUsuario.nuevaSolicitudTaxista(nombreTaxista, correo);
                                                            perfilTaxista.setRol(RolUsuario.TAXISTA);
                                                            perfilTaxista.setEstado(EstadoCuenta.ACTIVO);
                                                            perfilTaxista.setEstadoAprobacion(EstadoAprobacion.APROBADO);
                                                            if (placaTaxista != null) {
                                                                perfilTaxista.setPlaca(placaTaxista);
                                                            }
                                                            usuarios.crear(uExistente.getUid(), perfilTaxista, ign -> {
                                                                new SesionTaxistaManager(this).setIdTaxistaApi(taxistaApiId);
                                                                validarPerfil(uExistente, true);
                                                            }, errCrear -> {
                                                                Log.w(TAG, "No se pudo crear perfil faltante en Firestore para usuario Auth existente", errCrear);
                                                                mostrarCargando(false);
                                                                manejarErrorLoginCorreo(errorOriginal);
                                                            });
                                                        } else {
                                                            new SesionTaxistaManager(this).setIdTaxistaApi(taxistaApiId);
                                                            validarPerfil(uExistente, true);
                                                        }
                                                    }, errObtener -> {
                                                        mostrarCargando(false);
                                                        manejarErrorLoginCorreo(errorOriginal);
                                                    });
                                                } else {
                                                    mostrarCargando(false);
                                                    manejarErrorLoginCorreo(errorOriginal);
                                                }
                                            })
                                            .addOnFailureListener(eLoginExistente -> {
                                                Log.w(TAG, "Falló signIn con credenciales existentes al sincronizar taxista", eLoginExistente);
                                                mostrarCargando(false);
                                                manejarErrorLoginCorreo(errorOriginal);
                                            });
                                } else {
                                    mostrarCargando(false);
                                    manejarErrorLoginCorreo(errorOriginal);
                                }
                            });
                },
                errApi -> {
                    Log.w(TAG, "Falló la consulta al intentar sincronizar taxista", errApi);
                    mostrarCargando(false);
                    manejarErrorLoginCorreo(errorOriginal);
                });
    }

    private void manejarErrorLoginCorreo(Exception e) {
        if (e instanceof FirebaseAuthInvalidCredentialsException
                || e instanceof FirebaseAuthInvalidUserException) {
            binding.tilContrasena.setError(getString(R.string.login_error_credenciales));
            binding.etContrasenaLogin.requestFocus();
        } else if (e instanceof FirebaseTooManyRequestsException) {
            Toast.makeText(this, R.string.login_error_demasiados_intentos, Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, ErroresFirebase.mensaje(this, e), Toast.LENGTH_LONG).show();
        }
    }

    private void enviarRecuperacionContrasena() {
        limpiarError(binding.tilCorreo);
        String correo = textoDe(binding.etCorreoLogin).trim();

        if (correo.isEmpty()) {
            binding.tilCorreo.setError(getString(R.string.login_reset_ingresa_correo));
            binding.etCorreoLogin.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            binding.tilCorreo.setError(getString(R.string.cliente_correo_invalido));
            binding.etCorreoLogin.requestFocus();
            return;
        }

        ocultarTeclado();
        mostrarCargando(true);
        FirebaseAuth.getInstance().setLanguageCode(IDIOMA_CORREOS);
        FirebaseAuth.getInstance().sendPasswordResetEmail(correo)
                .addOnSuccessListener(unused -> {
                    mostrarCargando(false);
                    Toast.makeText(this, getString(R.string.login_reset_enviado, correo), Toast.LENGTH_LONG).show();
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "No se pudo enviar recuperación de contraseña", e);
                    mostrarCargando(false);
                    Toast.makeText(this, R.string.login_reset_error, Toast.LENGTH_LONG).show();
                });
    }

    private void limpiarError(TextInputLayout layout) {
        if (layout.getError() != null) {
            layout.setError(null);
        }
        if (layout.isErrorEnabled()) {
            layout.setErrorEnabled(false);
        }
    }

    private String textoDe(TextInputEditText input) {
        return input.getText() != null ? input.getText().toString() : "";
    }

    private void ocultarTeclado() {
        View foco = getCurrentFocus();
        if (foco == null) foco = binding.getRoot();
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(foco.getWindowToken(), 0);
        }
    }

    private void abrirFirebaseUiGoogle() {
        List<AuthUI.IdpConfig> proveedores;
        try {
            proveedores = Collections.singletonList(
                    new AuthUI.IdpConfig.GoogleBuilder().build()
            );
        } catch (IllegalStateException e) {
            Log.w(TAG, "Inicio con Google no configurado", e);
            Toast.makeText(this, "Inicio con Google no disponible", Toast.LENGTH_SHORT).show();
            return;
        }
        lanzarFirebaseUi(proveedores);
    }

    private void lanzarFirebaseUi(List<AuthUI.IdpConfig> proveedores) {
        Intent intent = AuthUI.getInstance()
                .createSignInIntentBuilder()
                .setAvailableProviders(proveedores)
                .setCredentialManagerEnabled(false)
                .setTheme(R.style.Theme_RoomTrip_FirebaseUI)
                .build();
        signInLauncher.launch(intent);
    }

    private void alVolverDeFirebaseUi(FirebaseAuthUIAuthenticationResult resultado) {
        if (resultado.getResultCode() == RESULT_OK && FirebaseAuth.getInstance().getCurrentUser() != null) {
            Log.d(TAG, "Firebase uid: " + FirebaseAuth.getInstance().getCurrentUser().getUid());
            correoVerificacionEnviado = false;
            validarUsuario(true);
            return;
        }
        IdpResponse respuesta = resultado.getIdpResponse();
        if (respuesta == null) {
            Log.d(TAG, "El usuario canceló el login");
            return;
        }
        Log.e(TAG, "Error en el login de FirebaseUI", respuesta.getError());
        Toast.makeText(this, R.string.login_error_firebase_ui, Toast.LENGTH_LONG).show();
    }

    /**
     * Valida al usuario autenticado: correo verificado → documento en Firestore → rol y estado.
     * {@code inicioExplicito} es true si acaba de iniciar sesión (y no al reabrir la app).
     */
    private void validarUsuario(boolean inicioExplicito) {
        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();
        if (usuario == null) {
            mostrarCargando(false);
            return;
        }
        mostrarCargando(true);

        // reload() trae el estado actual de la cuenta (por ejemplo, si ya verificó el correo). Clase 10
        usuario.reload().addOnCompleteListener(tarea -> {
            if (!tarea.isSuccessful()) {
                Exception e = tarea.getException();
                if (e instanceof FirebaseAuthInvalidUserException) {
                    // La cuenta se eliminó o deshabilitó en la consola de Firebase
                    Log.w(TAG, "La cuenta ya no es válida", e);
                    rechazar(R.string.login_cuenta_desactivada);
                    return;
                }
                // Sin conexión: se continúa con los datos de la cuenta guardados en el teléfono
                Log.w(TAG, "No se pudo recargar el usuario; se usan los datos guardados", e);
            }
            FirebaseUser actual = FirebaseAuth.getInstance().getCurrentUser();
            if (actual == null) {
                mostrarCargando(false);
                return;
            }

            usuarios.obtener(actual.getUid(), perfil -> {
                if (perfil != null && perfil.getRol() == RolUsuario.TAXISTA) {
                    entrarSegunRol(actual, perfil, inicioExplicito);
                } else {
                    if (!actual.isEmailVerified()) {
                        pedirVerificacionDeCorreo(actual, inicioExplicito);
                        return;
                    }
                    if (perfil == null) {
                        buscarInvitacion(actual);
                    } else {
                        entrarSegunRol(actual, perfil, inicioExplicito);
                    }
                }
            }, e -> {
                Log.w(TAG, "No se pudo leer perfil al validar usuario", e);
                if (!actual.isEmailVerified()) {
                    pedirVerificacionDeCorreo(actual, inicioExplicito);
                    return;
                }
                validarPerfil(actual, inicioExplicito);
            });
        });
    }

    // ---------- Verificación de correo (Clase 10) ----------

    private void pedirVerificacionDeCorreo(FirebaseUser usuario, boolean inicioExplicito) {
        mostrarCargando(false);
        if (correoVerificacionEnviado) {
            // Tocó "Ya verifiqué" pero el enlace aún no se abrió
            Toast.makeText(this, R.string.login_verificacion_pendiente, Toast.LENGTH_SHORT).show();
        } else if (inicioExplicito) {
            enviarCorreoVerificacion(usuario, false);
        }
        mostrarDialogoVerificacion(usuario, inicioExplicito);
    }

    private void enviarCorreoVerificacion(FirebaseUser usuario, boolean avisarAlEnviar) {
        correoVerificacionEnviado = true;
        FirebaseAuth.getInstance().setLanguageCode(IDIOMA_CORREOS);
        usuario.sendEmailVerification().addOnCompleteListener(tarea -> {
            if (tarea.isSuccessful()) {
                Log.d(TAG, "Correo de verificación enviado");
                if (avisarAlEnviar) {
                    Toast.makeText(this, R.string.login_verificacion_reenviada, Toast.LENGTH_SHORT).show();
                }
            } else {
                Log.w(TAG, "No se pudo enviar el correo de verificación", tarea.getException());
                Toast.makeText(this, R.string.login_verificacion_no_enviada, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void mostrarDialogoVerificacion(FirebaseUser usuario, boolean inicioExplicito) {
        if (isFinishing() || isDestroyed()) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.login_verificacion_titulo)
                .setMessage(getString(R.string.login_verificacion_mensaje, usuario.getEmail()))
                .setCancelable(false)
                .setPositiveButton(R.string.login_verificacion_ya_verifique, (d, w) -> {
                    correoVerificacionEnviado = true;
                    validarUsuario(inicioExplicito);
                })
                .setNeutralButton(R.string.login_verificacion_reenviar, (d, w) -> {
                    enviarCorreoVerificacion(usuario, true);
                    mostrarDialogoVerificacion(usuario, inicioExplicito);
                })
                .setNegativeButton(R.string.login_verificacion_cancelar, (d, w) -> {
                    cerrarSesionFirebase();
                    mostrarCargando(false);
                })
                .show();
    }

    // ---------- Perfil y rol en Firestore ----------

    private void validarPerfil(FirebaseUser usuario, boolean inicioExplicito) {
        usuarios.obtener(usuario.getUid(), perfil -> {
            if (perfil == null) {
                buscarInvitacion(usuario);
            } else {
                entrarSegunRol(usuario, perfil, inicioExplicito);
            }
        }, e -> fallar("No se pudo leer usuarios/" + usuario.getUid(), e));
    }

    /** Usuario sin perfil: ¿el Superadmin lo registró como administrador de un hotel? */
    private void buscarInvitacion(FirebaseUser usuario) {
        usuarios.obtenerInvitacion(usuario.getEmail(), invitacion -> {
            if (invitacion == null || invitacion.hotelId == null) {
                consultarApiTaxistasAntesDeElegir(usuario);
                return;
            }
            String nombre = usuario.getDisplayName() != null ? usuario.getDisplayName() : "";
            PerfilUsuario admin = PerfilUsuario.nuevoAdminHotel(nombre,
                    UsuarioRepository.claveCorreo(usuario.getEmail()), invitacion.hotelId, invitacion.hotelNombre);
            usuarios.crear(usuario.getUid(), admin, ignorado -> {
                RegistroEventos.registrar(RegistroEventos.ADMIN_HOTEL_ALTA, RolUsuario.ADMIN_HOTEL,
                        "Administrador del hotel " + invitacion.hotelNombre + " activó su cuenta");
                entrarSegunRol(usuario, admin, true);
            }, e -> fallar("No se pudo crear el perfil del administrador", e));
        }, e -> fallar("No se pudo leer la invitación", e));
    }

    private void consultarApiTaxistasAntesDeElegir(FirebaseUser usuario) {
        mostrarCargando(true);
        String correo = usuario.getEmail();
        if (correo == null || correo.isEmpty()) {
            mostrarCargando(false);
            elegirTipoDeCuenta(usuario);
            return;
        }

        TaxiServicios.repositorio().buscarPorCorreo(correo,
                taxista -> {
                    AccesoTaxista.Resultado resultado = AccesoTaxista.desdeTaxista(taxista);
                    if (resultado == AccesoTaxista.Resultado.PERMITIDO) {
                        final String taxistaApiId = taxista.getId();
                        final String nombreTaxista = taxista.nombreCompleto();
                        final String placaTaxista = taxista.getPlaca();

                        PerfilUsuario perfilTaxista = PerfilUsuario.nuevaSolicitudTaxista(nombreTaxista, correo);
                        perfilTaxista.setRol(RolUsuario.TAXISTA);
                        perfilTaxista.setEstado(EstadoCuenta.ACTIVO);
                        perfilTaxista.setEstadoAprobacion(EstadoAprobacion.APROBADO);
                        if (placaTaxista != null) {
                            perfilTaxista.setPlaca(placaTaxista);
                        }

                        usuarios.crear(usuario.getUid(), perfilTaxista, ignorado -> {
                            RegistroEventos.registrar(RegistroEventos.INICIO_SESION, RolUsuario.TAXISTA, "Sincronización automática de taxista desde API web (invocación Auth)");
                            new SesionTaxistaManager(this).setIdTaxistaApi(taxistaApiId);
                            entrarSegunRol(usuario, perfilTaxista, true);
                        }, eCrear -> {
                            Log.w(TAG, "No se pudo crear el perfil de Firestore para el taxista sincronizado en buscarInvitacion", eCrear);
                            mostrarCargando(false);
                            elegirTipoDeCuenta(usuario);
                        });
                    } else if (resultado == AccesoTaxista.Resultado.PENDIENTE) {
                        mostrarCargando(false);
                        rechazar(R.string.login_solicitud_pendiente);
                    } else if (resultado == AccesoTaxista.Resultado.RECHAZADO) {
                        mostrarCargando(false);
                        rechazar(R.string.login_solicitud_rechazada);
                    } else {
                        mostrarCargando(false);
                        elegirTipoDeCuenta(usuario);
                    }
                },
                errApi -> {
                    Log.w(TAG, "No se encontró taxista en la API al buscar invitación, procediendo a elegir tipo de cuenta", errApi);
                    mostrarCargando(false);
                    elegirTipoDeCuenta(usuario);
                });
    }

    /** Cuenta nueva sin invitación: el cliente completa sus datos; el taxista pide acceso. */
    private void elegirTipoDeCuenta(FirebaseUser usuario) {
        mostrarCargando(false);
        if (isFinishing() || isDestroyed()) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.login_cuenta_nueva_titulo)
                .setMessage(getString(R.string.login_cuenta_nueva_mensaje, usuario.getEmail()))
                .setCancelable(false)
                .setPositiveButton(R.string.login_cuenta_nueva_cliente, (d, w) -> {
                    mostrarCargando(true);
                    Intent intent = new Intent(this, RegistroActivity.class);
                    intent.putExtra(RegistroActivity.EXTRA_COMPLETAR_REGISTRO, true);
                    completarRegistroLauncher.launch(intent);
                })
                .setNeutralButton(R.string.login_cuenta_nueva_taxista, (d, w) -> crearSolicitudTaxista(usuario))
                .setNegativeButton(R.string.login_verificacion_cancelar, (d, w) -> cerrarSesionFirebase())
                .show();
    }

    /** El taxista queda PENDIENTE hasta que el Superadmin lo apruebe (Taxistas › Detalle). */
    private void crearSolicitudTaxista(FirebaseUser usuario) {
        mostrarCargando(true);
        PerfilUsuario solicitud = PerfilUsuario.nuevaSolicitudTaxista(usuario.getDisplayName(), usuario.getEmail());
        usuarios.crear(usuario.getUid(), solicitud, ignorado -> {
            RegistroEventos.registrar(RegistroEventos.TAXISTA_SOLICITUD_HABILITACION, RolUsuario.TAXISTA,
                    "Nueva solicitud de habilitación de taxista");
            rechazar(R.string.login_solicitud_creada);
        }, e -> fallar("No se pudo crear la solicitud del taxista", e));
    }

    private void entrarSegunRol(FirebaseUser usuario, PerfilUsuario perfil, boolean inicioExplicito) {
        if (perfil.getRol() == null) {
            rechazar(R.string.login_sin_rol);
            return;
        }
        if (perfil.getEstado() != EstadoCuenta.ACTIVO) {
            rechazar(R.string.login_cuenta_desactivada);
            return;
        }
        String nombre = perfil.nombreCompleto();
        if (nombre.isEmpty()) {
            nombre = usuario.getDisplayName() != null ? usuario.getDisplayName() : String.valueOf(usuario.getEmail());
        }

        Intent destino;
        switch (perfil.getRol()) {
            case TAXISTA:
                // La habilitación la decide la API (portal web); no se abre ninguna pantalla hasta saberla
                verificarTaxistaEnApi(usuario, perfil, nombre, inicioExplicito);
                return;

            case ADMIN_HOTEL:
                if (!perfil.puedeOperar()) {
                    rechazar(R.string.login_admin_sin_hotel);
                    return;
                }
                AdminSession.guardarHotel(this, perfil.getHotelId(), perfil.getHotelNombre());
                // MainActivity is the contenedor del admin de hotel (nav_graph con sus fragments)
                destino = new Intent(this, MainActivity.class);
                break;

            case CLIENTE:
                new SesionClienteManager(this).iniciarSesion(usuario.getUid(), nombre);
                destino = new Intent(this, HomeActivity.class);
                break;

            case SUPERADMIN:
            default:
                destino = new Intent(this, DashboardActivity.class);
                break;
        }

        if (inicioExplicito) {
            RegistroEventos.registrar(RegistroEventos.INICIO_SESION, perfil.getRol(), "Inicio de sesión");
        }
        startActivity(destino);
        finish();
    }

    // ---------- Taxista: la API manda ----------

    /** Consulta al portal de taxistas (por el correo de la cuenta) y entra solo si está APROBADO. */
    private void verificarTaxistaEnApi(FirebaseUser usuario, PerfilUsuario perfil, String nombre,
                                       boolean inicioExplicito) {
        mostrarCargando(true);
        TaxiServicios.repositorio().buscarPorCorreo(usuario.getEmail(),
                taxista -> {
                    AccesoTaxista.Resultado resultado = AccesoTaxista.desdeTaxista(taxista);
                    if (resultado == AccesoTaxista.Resultado.PERMITIDO) {
                        // Se guarda el id de la API: hace falta para actualizar su disponibilidad
                        new SesionTaxistaManager(this).setIdTaxistaApi(taxista.getId());
                    }
                    resolverAccesoTaxista(resultado, usuario, perfil, nombre, inicioExplicito);
                },
                e -> {
                    ApiException error = e instanceof ApiException
                            ? (ApiException) e : ApiException.desdeFallo(e);
                    Log.w(TAG, "No se pudo consultar al taxista en la API: " + error.getMessage());
                    if (error.esNoDisponible()) {
                        RegistroEventos.registrar(RegistroEventos.API_TAXISTAS_NO_DISPONIBLE, RolUsuario.TAXISTA,
                                "Login del taxista sin respuesta de la API de taxistas");
                    }
                    resolverAccesoTaxista(AccesoTaxista.desdeError(error), usuario, perfil, nombre,
                            inicioExplicito);
                });
    }

    private void resolverAccesoTaxista(AccesoTaxista.Resultado resultado, FirebaseUser usuario,
                                       PerfilUsuario perfil, String nombre, boolean inicioExplicito) {
        switch (resultado) {
            case PERMITIDO:
                abrirPanelTaxista(usuario, nombre, inicioExplicito);
                break;
            case SIN_CONFIGURAR:
                // Solo builds de desarrollo sin local.properties: se usa la aprobación de Firestore
                if (perfil.getEstadoAprobacion() == EstadoAprobacion.RECHAZADO) {
                    rechazar(R.string.login_solicitud_rechazada);
                } else if (!perfil.puedeOperar()) {
                    rechazar(R.string.login_solicitud_pendiente);
                } else {
                    abrirPanelTaxista(usuario, nombre, inicioExplicito);
                }
                break;
            case PENDIENTE:
                rechazar(R.string.login_solicitud_pendiente);
                break;
            case RECHAZADO:
                rechazar(R.string.login_solicitud_rechazada);
                break;
            case NO_REGISTRADO:
                rechazar(R.string.login_taxista_no_registrado);
                break;
            case SERVICIO_NO_DISPONIBLE:
                rechazar(R.string.login_taxista_servicio_no_disponible);
                break;
            case ERROR:
            default:
                rechazar(R.string.login_taxista_error_api);
                break;
        }
    }

    private void abrirPanelTaxista(FirebaseUser usuario, String nombre, boolean inicioExplicito) {
        SesionTaxistaManager sesionTaxista = new SesionTaxistaManager(this);
        if (usuario.getUid().equals(sesionTaxista.getIdTaxista())) {
            sesionTaxista.setNombre(nombre);                       // conserva su disponibilidad
        } else {
            sesionTaxista.iniciarSesion(usuario.getUid(), nombre); // SharedPreferences (Lab 5)
        }
        if (inicioExplicito) {
            RegistroEventos.registrar(RegistroEventos.INICIO_SESION, RolUsuario.TAXISTA, "Inicio de sesión");
        }
        startActivity(new Intent(this, SolicitadoActivity.class));
        finish();
    }

    // ---------- Helpers ----------

    /** No puede entrar: se cierra la sesión de Firebase y se explica el motivo. */
    private void rechazar(@StringRes int mensaje) {
        cerrarSesionFirebase();
        mostrarCargando(false);
        if (isFinishing() || isDestroyed()) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.login_no_puedes_ingresar)
                .setMessage(mensaje)
                .setPositiveButton(R.string.login_entendido, null)
                .show();
    }

    private void fallar(String detalle, Exception e) {
        Log.e(TAG, detalle, e);
        Toast.makeText(this, ErroresFirebase.mensaje(this, e), Toast.LENGTH_LONG).show();
        cerrarSesionFirebase();
        mostrarCargando(false);
    }

    /** Logout de Firebase (Clase 10: AuthUI.signOut) y limpieza de las sesiones locales. */
    private void cerrarSesionFirebase() {
        SesionFirebase.limpiarSesionesLocales(this);
        AuthUI.getInstance().signOut(this).addOnCompleteListener(tarea -> {
            if (!tarea.isSuccessful()) {
                Log.w(TAG, "No se pudo cerrar la sesión de Firebase", tarea.getException());
            }
        });
    }

    private void mostrarCargando(boolean cargando) {
        binding.progressLogin.setVisibility(cargando ? View.VISIBLE : View.GONE);
        binding.btnContinuarEmail.setEnabled(!cargando);
        binding.btnContinuarGoogle.setEnabled(!cargando);
        binding.tilCorreo.setEnabled(!cargando);
        binding.tilContrasena.setEnabled(!cargando);
        binding.btnIniciarSesionEmail.setEnabled(!cargando);
        binding.btnVolverOpciones.setEnabled(!cargando);
        binding.tvOlvideContrasena.setEnabled(!cargando);
        binding.tvRegistrarse.setEnabled(!cargando);
    }
}
